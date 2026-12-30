import Keycloak from "keycloak-js";

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || "http://localhost:8080",
  realm: "ecommerce",
  clientId: "ecommerce-app",
});

let ready = null;
const loginAfterLogoutKey = "vendo-login-after-logout";

export function initAuth() {
  if (!ready) {
    ready = keycloak.init({
      onLoad: "check-sso",
      pkceMethod: "S256",
      checkLoginIframe: false,
    }).then(async (authenticated) => {
      if (sessionStorage.getItem(loginAfterLogoutKey) === "true") {
        sessionStorage.removeItem(loginAfterLogoutKey);
        if (!authenticated) {
          await keycloak.login({ prompt: "login", redirectUri: window.location.origin });
        }
      }
      return authenticated;
    });
  }
  return ready;
}

export function login() {
  return keycloak.login();
}

export function logout() {
  sessionStorage.setItem(loginAfterLogoutKey, "true");
  return keycloak.logout({ redirectUri: window.location.origin }).catch((error) => {
    sessionStorage.removeItem(loginAfterLogoutKey);
    throw error;
  });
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
