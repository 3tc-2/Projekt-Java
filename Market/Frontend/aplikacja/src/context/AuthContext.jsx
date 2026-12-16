import { createContext, useCallback, useContext, useEffect, useState } from "react";
import * as api from "../api/api.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  // user === null -> niezalogowany; loading -> jeszcze sprawdzamy sesję (GET /api/auth/me)
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Po odświeżeniu strony pytamy backend, czy sesja nadal jest ważna.
  useEffect(() => {
    let cancelled = false;

    api
      .getProfile()
      .then((profile) => {
        if (!cancelled) setUser(profile);
      })
      .catch(() => {
        if (!cancelled) setUser(null);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, []);

  const login = useCallback(async (loginName, password) => {
    await api.login(loginName, password);
    // /login zwraca tylko userId i login, więc pełny profil pobieramy z /me.
    setUser(await api.getProfile());
  }, []);

  const register = useCallback(async (data) => {
    await api.register(data);
  }, []);

  const logout = useCallback(async () => {
    try {
      await api.logout();
    } finally {
      setUser(null);
    }
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth musi być użyty wewnątrz <AuthProvider>");
  }
  return context;
}
