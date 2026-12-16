// Klient API do backendu Market (Spring Boot).
//
// Zasady (wg REACT_INTEGRATION.md z backendu):
//  - każde żądanie idzie z credentials: "include" (ciasteczko sesyjne),
//  - przed POST/PUT/PATCH/DELETE pobieramy świeży token CSRF z /api/auth/csrf,
//  - nic (hasła, tokenów, sesji) nie zapisujemy w localStorage.
//
// Domyślnie adres jest pusty, czyli żądania idą na /api/... przez proxy Vite.
// Gdyby proxy było niepotrzebne, można ustawić VITE_API_URL=http://localhost:8080.
const API_URL = import.meta.env.VITE_API_URL ?? "";

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

async function readBody(response) {
  const contentType = response.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    return response.json();
  }
  return null;
}

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_URL}${path}`, {
      credentials: "include",
      ...options,
    });
  } catch {
    throw new ApiError(
      "Nie można połączyć się z serwerem. Sprawdź, czy backend działa.",
      0,
    );
  }

  const data = await readBody(response);

  if (!response.ok) {
    throw new ApiError(
      data?.error || `Błąd serwera (HTTP ${response.status})`,
      response.status,
    );
  }
  return data;
}

async function getCsrf() {
  return request("/api/auth/csrf");
}

async function sendWithCsrf(method, path, payload) {
  const csrf = await getCsrf();
  const hasBody = payload !== undefined;

  return request(path, {
    method,
    headers: {
      ...(hasBody ? { "Content-Type": "application/json" } : {}),
      [csrf.headerName]: csrf.token,
    },
    ...(hasBody ? { body: JSON.stringify(payload) } : {}),
  });
}

// ---------- Uwierzytelnianie ----------

export function register({ imie, nazwisko, login, haslo, email }) {
  return sendWithCsrf("POST", "/api/auth/register", {
    imie,
    nazwisko,
    login,
    haslo,
    email,
  });
}

export function login(loginName, haslo) {
  return sendWithCsrf("POST", "/api/auth/login", { login: loginName, haslo });
}

export function logout() {
  return sendWithCsrf("POST", "/api/auth/logout");
}

// Zwraca dane zalogowanego użytkownika albo null, gdy nie ma ważnej sesji (401).
export async function getProfile() {
  try {
    return await request("/api/auth/me");
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null;
    throw error;
  }
}

// ---------- Ogłoszenia ----------

// Parametry: q, category, minPrice, maxPrice, userId, sortBy, direction, page, size.
export function getOffers(params = {}) {
  const query = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== "") {
      query.set(key, value);
    }
  }
  const suffix = query.toString() ? `?${query}` : "";
  return request(`/api/offers${suffix}`);
}
