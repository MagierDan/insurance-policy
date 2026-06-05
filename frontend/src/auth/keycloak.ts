import Keycloak from 'keycloak-js';

const SKIP_AUTH = import.meta.env.VITE_SKIP_AUTH === 'true';

const keycloak = SKIP_AUTH ? null : new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8280',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'insurance-policy',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'insurance-policy-app',
});

let initialized = false;

export async function initKeycloak(): Promise<boolean> {
  if (SKIP_AUTH) {
    initialized = true;
    return true;
  }

  if (initialized) return keycloak!.authenticated ?? false;

  const authenticated = await keycloak!.init({
    onLoad: 'login-required',
    checkLoginIframe: false,
  });
  initialized = true;

  if (authenticated) {
    setInterval(async () => {
      try {
        await keycloak!.updateToken(30);
      } catch {
        keycloak!.login();
      }
    }, 10000);
  }

  return authenticated;
}

export function getToken(): string | undefined {
  if (SKIP_AUTH) return undefined;
  return keycloak?.token;
}

export function getUsername(): string | undefined {
  if (SKIP_AUTH) return 'test-user';
  return keycloak?.tokenParsed?.preferred_username;
}

export function getRoles(): string[] {
  if (SKIP_AUTH) return ['ADMIN'];
  return keycloak?.tokenParsed?.realm_access?.roles ?? [];
}

export function hasRole(role: string): boolean {
  return getRoles().includes(role);
}

export function logout(): void {
  if (SKIP_AUTH) return;
  keycloak?.logout();
}

export { keycloak };
