import { Component, OnInit } from '@angular/core';
import { KeycloakService } from 'keycloak-angular';
import { KeycloakProfile } from 'keycloak-js';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  public profile?: KeycloakProfile;

  constructor(public keycloakService: KeycloakService) {}

  ngOnInit(): void {
    if (this.keycloakService.isLoggedIn()) {
      this.keycloakService.loadUserProfile().then((profile) => (this.profile = profile));
    }
  }

  hasRole(role: string): boolean {
    return this.keycloakService.getUserRoles().includes(role);
  }

  async handleLogin() {
    await this.keycloakService.login({ redirectUri: window.location.origin });
  }

  handleRegister() {
    this.keycloakService.register({ redirectUri: window.location.origin });
  }

  handleAccount() {
    this.keycloakService.getKeycloakInstance().accountManagement();
  }

  handleLogout() {
    this.keycloakService.logout(window.location.origin);
  }
}
