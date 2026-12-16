import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import { useTheme } from "../context/ThemeContext.jsx";
import "../styles/profile.css";

const THEME_OPTIONS = [
  { value: "dark", label: "Ciemny" },
  { value: "light", label: "Jasny" },
];

export default function Profile() {
  const { user, loading } = useAuth();
  const { theme, setTheme } = useTheme();

  const fullName = user ? `${user.imie ?? ""} ${user.nazwisko ?? ""}`.trim() : "";
  const initial = (user?.imie || user?.login || "?").charAt(0).toUpperCase();

  return (
    <main className="profile-page">
      <div className="profile-card">
        <Link className="profile-back" to="/">
          ← Wróć do ogłoszeń
        </Link>
        <h1 className="profile-title">Profil</h1>

        {!loading && user && (
          <>
            <div className="profile-avatar" aria-hidden="true">
              {initial}
            </div>
            <p className="profile-name">{fullName}</p>
            <section className="profile-section" aria-label="Dane konta">
              <dl>
                <div className="profile-field">
                  <dt>Login</dt>
                  <dd>{user.login}</dd>
                </div>
                <div className="profile-field">
                  <dt>E-mail</dt>
                  <dd>{user.email}</dd>
                </div>
              </dl>
            </section>
          </>
        )}

        {!loading && !user && (
          <section className="profile-section">
            <p>
              Nie jesteś zalogowany. <Link to="/login">Zaloguj się</Link>, aby
              zobaczyć dane konta.
            </p>
          </section>
        )}

        <section className="profile-section" aria-label="Ustawienia">
          <fieldset className="theme-options">
            <legend>Motyw</legend>
            {THEME_OPTIONS.map((option) => (
              <label key={option.value} className="theme-option">
                <input
                  type="radio"
                  name="theme"
                  value={option.value}
                  checked={theme === option.value}
                  onChange={() => setTheme(option.value)}
                />
                {option.label}
              </label>
            ))}
          </fieldset>
        </section>
      </div>
    </main>
  );
}
