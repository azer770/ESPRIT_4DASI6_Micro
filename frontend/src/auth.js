import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || "http://localhost:8080",
  realm: "ecommerce",
  clientId: "ecommerce-app",
});

let ready = null;

export function initAuth() {
  if (!ready) {
    ready = keycloak.init({
      onLoad: "check-sso",
      pkceMethod: "S256",
      checkLoginIframe: false,
    });
  }
  return ready;
}

export function login() {
  return keycloak.login();
}

export function logout() {
  return keycloak.logout({ redirectUri: window.location.origin });
}

export function isAuthenticated() {
  return Boolean(keycloak.authenticated);
}

export function token() {
  return keycloak.token;
}

export function profile() {
  const parsed = keycloak.tokenParsed || {};
  return {
    username: parsed.preferred_username || "",
    userId: parsed.userId == null ? null : Number(parsed.userId),
    roles: parsed.realm_access?.roles || [],
  };
}

export async function authHeader() {
  if (!keycloak.authenticated) return {};
  await keycloak.updateToken(30);
  return { Authorization: `Bearer ${keycloak.token}` };
}
