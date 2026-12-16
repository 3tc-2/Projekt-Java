import { createContext, useCallback, useContext, useEffect, useState } from "react";

const STORAGE_KEY = "wisniet-theme";
const THEMES = ["dark", "light"];

// Domyślnie ciemny motyw. W localStorage trzymamy wyłącznie wybór motywu (nie dane użytkownika).
function readStoredTheme() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    return THEMES.includes(stored) ? stored : "dark";
  } catch {
    return "dark";
  }
}

const ThemeContext = createContext(null);

export function ThemeProvider({ children }) {
  const [theme, setThemeState] = useState(readStoredTheme);

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
  }, [theme]);

  const setTheme = useCallback((next) => {
    if (!THEMES.includes(next)) return;
    setThemeState(next);
    try {
      localStorage.setItem(STORAGE_KEY, next);
    } catch {
      // Brak dostępu do localStorage: motyw działa do końca sesji.
    }
  }, []);

  return (
    <ThemeContext.Provider value={{ theme, setTheme }}>
      {children}
    </ThemeContext.Provider>
  );
}

// eslint-disable-next-line react-refresh/only-export-components
export function useTheme() {
  const context = useContext(ThemeContext);
  if (!context) {
    throw new Error("useTheme musi być użyty wewnątrz <ThemeProvider>");
  }
  return context;
}
