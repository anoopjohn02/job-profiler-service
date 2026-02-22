// auth-lite.js  –  Minimal Keycloak OAuth2 PKCE Auth for multi-page sites
// Works with: Keycloak (public client, standard OpenID Connect endpoints)

const AuthLite = (function () {
  const config = {
    url: `${window.__ENV__.API_KC_URL}`,// Keycloak base URL (no /realms)
    realm: "master",                    // Realm name
    clientId: "ai-job-search",          // Client ID
    redirectUri: window.location.origin + window.location.pathname,
    scope: "openid profile email",
  };

  const endpoints = {
    auth: () => `${config.url}/realms/${config.realm}/protocol/openid-connect/auth`,
    token: () => `${config.url}/realms/${config.realm}/protocol/openid-connect/token`,
    logout: () => `${config.url}/realms/${config.realm}/protocol/openid-connect/logout`,
    userinfo: () => `${config.url}/realms/${config.realm}/protocol/openid-connect/userinfo`,
  };

  /* ------------------------- Helpers ------------------------- */

  function generateVerifier() {
    const array = new Uint8Array(32);
    crypto.getRandomValues(array);
    return base64url(array);
  }

  async function generateChallenge(v) {
    const data = new TextEncoder().encode(v);
    const digest = await crypto.subtle.digest("SHA-256", data);
    return base64url(new Uint8Array(digest));
  }

  function base64url(buffer) {
    return btoa(String.fromCharCode.apply(null, buffer))
      .replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  }

  function storeTokens(t) {
    localStorage.setItem("kc_access_token", t.access_token);
    localStorage.setItem("kc_refresh_token", t.refresh_token);
    localStorage.setItem("kc_id_token", t.id_token);
    localStorage.setItem("kc_expires", Date.now() + t.expires_in * 1000);
  }

  function clearTokens() {
    localStorage.removeItem("kc_access_token");
    localStorage.removeItem("kc_refresh_token");
    localStorage.removeItem("kc_id_token");
    localStorage.removeItem("kc_expires");
  }

  function getToken() { return localStorage.getItem("kc_access_token"); }
  function getRefreshToken() { return localStorage.getItem("kc_refresh_token"); }
  function tokenExpired() {
    const exp = parseInt(localStorage.getItem("kc_expires") || "0");
    return Date.now() > exp - 30000; // refresh 30s early
  }

  /* ------------------------- Core Flow ------------------------- */

  async function login() {
    const verifier = generateVerifier();
    const challenge = await generateChallenge(verifier);
    sessionStorage.setItem("pkce_verifier", verifier);

    const params = new URLSearchParams({
      client_id: config.clientId,
      response_type: "code",
      redirect_uri: config.redirectUri,
      scope: config.scope,
      code_challenge: challenge,
      code_challenge_method: "S256",
    });
    window.location.href = `${endpoints.auth()}?${params}`;
  }

  async function handleRedirect() {
    const params = new URLSearchParams(window.location.search);
    const code = params.get("code");
    if (!code) return false; // not a redirect

    const verifier = sessionStorage.getItem("pkce_verifier");
    if (!verifier) return false;

    const body = new URLSearchParams({
      grant_type: "authorization_code",
      client_id: config.clientId,
      code,
      redirect_uri: config.redirectUri,
      code_verifier: verifier,
    });

    const resp = await fetch(endpoints.token(), {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body,
    });
    const data = await resp.json();

    if (data.access_token) {
      storeTokens(data);
      window.history.replaceState({}, document.title, config.redirectUri);
      return true;
    }
    console.error("Token exchange failed:", data);
    return false;
  }

  async function refreshToken() {
    const refresh = getRefreshToken();
    if (!refresh) return false;

    const body = new URLSearchParams({
      grant_type: "refresh_token",
      client_id: config.clientId,
      refresh_token: refresh,
    });

    const resp = await fetch(endpoints.token(), {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body,
    });
    const data = await resp.json();
    if (data.access_token) {
      storeTokens(data);
      return true;
    } else {
      console.warn("Token refresh failed:", data);
      clearTokens();
      return false;
    }
  }

  async function ensureToken() {
    if (!getToken()) return false;
    if (tokenExpired()) await refreshToken();
    return !!getToken();
  }

  async function authenticatedFetch(url, options = {}) {
    const ok = await ensureToken();
    if (!ok) return login();

    const headers = {
      ...options.headers,
      Authorization: `Bearer ${getToken()}`,
    };
    const response = await fetch(url, { ...options, headers });
    // 2. If unauthorized (token missing/expired) → login again
    if (response.status === 401) {
        alert("Your session has expired. You will be redirected to login.");
        return AuthLite.login();
    }
    // 3. Forbidden → user lacks required roles → show popup
    if (response.status === 403) {
        alert("You do not have permission to access this feature.");
        return response; // still return so UI can handle it if needed
    }
     return response;
  }

  async function userInfo() {
    const ok = await ensureToken();
    if (!ok) return null;
    const resp = await fetch(endpoints.userinfo(), {
      headers: { Authorization: `Bearer ${getToken()}` },
    });
    return await resp.json();
  }

  function logout() {
    const refresh = getRefreshToken();
    clearTokens();
    const p = new URLSearchParams({
      client_id: config.clientId,
      post_logout_redirect_uri: config.redirectUri,
    });
    window.location.href = `${endpoints.logout()}?${p}`;
  }

  return {
    config,
    login,
    logout,
    handleRedirect,
    authenticatedFetch,
    userInfo,
    getToken,
    ensureToken,
    refreshToken,
  };
})();

document.addEventListener("DOMContentLoaded", async () => {
    // 1. Handle login redirect if coming back from Keycloak
    const redirected = await AuthLite.handleRedirect();

    // 2. Check if already authenticated
    const loggedIn = await AuthLite.ensureToken();

    if (!loggedIn) {
      console.log("User not logged in → redirecting...");
      return AuthLite.login();
    }

    // 3. Get user info
    const info = await AuthLite.userInfo();
    console.log("User info:", info);
    document.getElementById("user").textContent = info?.name || info?.preferred_username;

    // 4. Example: secure API call
    //const res = await AuthLite.authenticatedFetch("/api/protected");
});
