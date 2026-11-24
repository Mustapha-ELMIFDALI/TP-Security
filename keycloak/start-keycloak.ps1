# Demarre Keycloak 23 en mode dev (http://localhost:8080) et importe bdcc-realm au premier lancement.
# Admin local : admin / admin
$kc = Join-Path $PSScriptRoot '..\tools\keycloak-23.0.7'
if (-not (Test-Path "$kc\bin\kc.bat")) {
    Write-Error "Keycloak introuvable : extraire keycloak-23.0.7.zip dans le dossier tools (voir README)."
    exit 1
}

New-Item -ItemType Directory -Force "$kc\data\import" | Out-Null
Copy-Item "$PSScriptRoot\bdcc-realm.json" "$kc\data\import\bdcc-realm.json" -Force

$env:KEYCLOAK_ADMIN = 'admin'
$env:KEYCLOAK_ADMIN_PASSWORD = 'admin'
& "$kc\bin\kc.bat" start-dev --import-realm
