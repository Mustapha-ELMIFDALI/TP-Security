# TP Security - Keycloak, Spring Boot et Angular

Petite application e-commerce sécurisée avec Keycloak (OAuth2 / OpenID Connect) : deux microservices Spring Boot et un frontend Angular.

- **Partie 1** : mise en place de Keycloak et test de l'authentification avec Postman.
- **Partie 2** : sécuriser le backend, la communication entre les microservices et le frontend.

## Architecture

```
Angular (4200) ----- login / redirection -----> Keycloak (8080)
   |  Authorization: Bearer <JWT>                  ^
   |                                               | clé publique (certs)
   +--> inventory-service (8087) ------------------+
   |          ^                                    |
   |          | OpenFeign + même JWT               |
   +--> order-service (8088) ----------------------+
```

- **inventory-service** : les produits.
- **order-service** : les commandes. Il appelle `inventory-service` avec OpenFeign pour récupérer le nom des produits.
- **ecom-app-angular** : le frontend.
- **keycloak** : la définition de la realm `bdcc-realm` et le script de démarrage.
- **postman** : la collection de tests.

Versions : Keycloak 23.0.7, Spring Boot 3.2.2, Java 21, Angular 17. L'énoncé parle de Keycloak 19, mais les vidéos de la partie 2 utilisent la version 23.

La gateway, Eureka et le config server ne font pas partie de ce TP. Les dépendances client sont là mais désactivées dans `application.properties`.

## Lancer le projet

**1. Keycloak** : télécharger [keycloak-23.0.7.zip](https://github.com/keycloak/keycloak/releases/download/23.0.7/keycloak-23.0.7.zip) et l'extraire dans le dossier `tools`, puis :

```powershell
powershell -ExecutionPolicy Bypass -File keycloak\start-keycloak.ps1
```

Le script crée le compte `admin` / `admin` et importe la realm au premier lancement. Console : http://localhost:8080

**2. Les microservices** (un terminal pour chacun) :

```powershell
.\mvnw.cmd -pl inventory-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl order-service spring-boot:run
```

**3. Le frontend** :

```powershell
cd ecom-app-angular; npm install; npm start
```

Application : http://localhost:4200

| Utilisateur | Mot de passe | Rôles |
|---|---|---|
| user1 | 1234 | USER |
| user2 | 1234 | USER, ADMIN |

## Partie 1 : Keycloak

La realm est importée depuis `keycloak/bdcc-realm.json`. Pour la refaire à la main dans la console :

1. **Create realm** : `bdcc-realm`
2. **Clients > Create client** :
   - `app-test` avec *Client authentication* et *Service accounts roles* activés (client avec secret, pour Postman)
   - `ecom-client-ang` public, avec *Valid redirect URIs* `http://localhost:4200/*` et *Web origins* `http://localhost:4200`
3. **Realm roles** : `USER` et `ADMIN`
4. **Users** : `user1` et `user2`, avec un mot de passe non temporaire
5. **Users > Role mapping** : affecter les rôles

Il y a deux clients parce qu'une application Angular ne peut pas garder un secret : son client doit être public.

### Tests avec Postman

Importer `postman/tp-security.postman_collection.json`. Toutes les demandes de token sont des `POST` en `x-www-form-urlencoded` vers :

```
http://localhost:8080/realms/bdcc-realm/protocol/openid-connect/token
```

| Test | Paramètres (en plus de `client_id` et `client_secret`) | Résultat |
|---|---|---|
| Mot de passe | `grant_type=password`, `username`, `password` | access token + refresh token |
| Refresh token | `grant_type=refresh_token`, `refresh_token` | nouvel access token + nouveau refresh token |
| Client secret | `grant_type=client_credentials` | access token seulement, au nom de `service-account-app-test` |

Quand *Client authentication* est activé, le `client_secret` est obligatoire même avec un mot de passe, sinon Keycloak répond 401.

### Contenu des deux JWT

| | Access token | Refresh token |
|---|---|---|
| Signature (`alg`) | RS256 : vérifiable par les microservices avec la clé publique | HS256 : vérifiable seulement par Keycloak |
| `typ` | `Bearer` | `Refresh` |
| `iss` | la realm | la realm |
| `aud` | `account` | la realm elle-même |
| `sub` | id de l'utilisateur | id de l'utilisateur |
| `azp` | le client (`app-test`) | le client (`app-test`) |
| Rôles | `realm_access.roles`, `resource_access` | aucun |
| Profil | `preferred_username`, `name`, `email`... | aucun |
| Utilisation | envoyé aux microservices à chaque requête | envoyé seulement à Keycloak pour renouveler les tokens |

### Paramètres des tokens

| Paramètre | Où | Défaut | Ici |
|---|---|---|---|
| Durée de l'access token | Realm settings > Tokens > Access Token Lifespan | 5 min | 10 min |
| Durée du refresh token | Realm settings > Sessions > SSO Session Idle | 30 min | 60 min |

On voit le changement dans `expires_in` et `refresh_expires_in` de la réponse.

### Autres options

- **Inscription, mot de passe oublié, remember me** : Realm settings > Login (activés). L'envoi d'email demande de configurer un serveur SMTP.
- **Rôle par défaut** : un nouvel inscrit reçoit `USER` (Realm settings > User registration).
- **Politique de mot de passe** : Authentication > Policies. 8 caractères, 1 chiffre, 1 majuscule, 1 caractère spécial, différent du username et des 3 derniers. `user1` et `user2` gardent `1234` parce que leurs mots de passe sont importés déjà hashés.
- **OTP** : Users > user2 > Required user actions > *Configure OTP*, puis scanner le QR code avec Google Authenticator. Non activé par défaut : l'authentification par mot de passe dans Postman échoue tant que l'OTP n'est pas configuré.

## Partie 2 : sécurité de l'application

### Backend

- `SecurityConfig` : session stateless, CSRF désactivé, CORS autorisé pour `http://localhost:4200`, toutes les requêtes authentifiées sauf Swagger et la console H2.
- `JwtAuthConverter` : par défaut Spring Security lit seulement `scope`. Cette classe ajoute les rôles que Keycloak met dans `realm_access.roles`.
- `FeignInterceptor` (order-service) : récupère le JWT dans le contexte de sécurité et l'ajoute dans le header `Authorization` des appels vers `inventory-service`. Sans lui, `inventory-service` répond 401.

| Méthode | URL | Rôle |
|---|---|---|
| GET | `http://localhost:8087/api/products` | ADMIN |
| GET | `http://localhost:8087/api/products/{id}` | USER |
| GET | `http://localhost:8087/api/auth` | authentifié (affiche le contexte de sécurité) |
| GET | `http://localhost:8088/api/orders` | USER |
| GET | `http://localhost:8088/api/orders/{id}` | USER |

Sans token la réponse est 401, avec un token sans le bon rôle c'est 403.

- Swagger : http://localhost:8087/swagger-ui.html et http://localhost:8088/swagger-ui.html
- Console H2 : `/h2-console` avec `jdbc:h2:mem:products-db` ou `jdbc:h2:mem:orders-db`

### Frontend

- `app.module.ts` : initialise Keycloak au démarrage (`check-sso`). L'intercepteur de `keycloak-angular` ajoute le JWT à chaque requête.
- `AuthGuard` : redirige vers Keycloak si l'utilisateur n'est pas connecté, puis vérifie les rôles de la route.
- Le menu *Products* est affiché seulement pour un ADMIN.
- La page *Customers* sert à tester le rôle USER, il n'y a pas encore de customer-service.
