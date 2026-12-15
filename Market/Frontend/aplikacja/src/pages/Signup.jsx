import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";
import "../styles/auth.css";

export default function Signup() {
  const [message, setMessage] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const { user, register, login } = useAuth();
  const navigate = useNavigate();

  // Zalogowany użytkownik nie ma po co oglądać formularza rejestracji.
  if (user) {
    return <Navigate to="/" replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);
    const password = String(formData.get("password"));
    const passwordConfirmation = String(formData.get("passwordConfirmation"));

    if (password !== passwordConfirmation) {
      setMessage("Podane hasła nie są takie same.");
      return;
    }

    // Backend wymaga osobno imienia i nazwiska, a formularz ma jedno pole:
    // pierwsze słowo to imię, reszta to nazwisko.
    const [imie, ...resztaNazwiska] = String(formData.get("name"))
      .trim()
      .split(/\s+/);
    const nazwisko = resztaNazwiska.join(" ");

    if (!imie || !nazwisko) {
      setMessage("Podaj imię i nazwisko (oddzielone spacją).");
      return;
    }

    const loginName = String(formData.get("login")).trim();
    const email = String(formData.get("email")).trim().toLowerCase();

    setSubmitting(true);
    setMessage("");

    try {
      await register({ imie, nazwisko, login: loginName, haslo: password, email });
    } catch (error) {
      setMessage(error.message);
      setSubmitting(false);
      return;
    }

    // Rejestracja nie loguje automatycznie, więc robimy to od razu po niej.
    try {
      await login(loginName, password);
      navigate("/");
    } catch {
      navigate("/login");
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card" aria-labelledby="signup-title">
        <Link className="auth-brand" to="/">
          WIŚNIET
        </Link>
        <h1 className="auth-title" id="signup-title">
          Utwórz konto
        </h1>
        <p className="auth-description">
          Zarejestruj się, aby korzystać z WIŚNIET.
        </p>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-label" htmlFor="signup-name">
            Imię i nazwisko
          </label>
          <input
            className="auth-input"
            type="text"
            id="signup-name"
            name="name"
            autoComplete="name"
            required
          />

          <label className="auth-label" htmlFor="signup-login">
            Login
          </label>
          <input
            className="auth-input"
            type="text"
            id="signup-login"
            name="login"
            autoComplete="username"
            minLength="3"
            maxLength="50"
            pattern="[a-zA-Z0-9._\-]+"
            title="Litery, cyfry oraz znaki . _ - (3-50 znaków)"
            required
          />

          <label className="auth-label" htmlFor="signup-email">
            Adres e-mail
          </label>
          <input
            className="auth-input"
            type="email"
            id="signup-email"
            name="email"
            autoComplete="email"
            required
          />

          <label className="auth-label" htmlFor="signup-password">
            Hasło
          </label>
          <input
            className="auth-input"
            type="password"
            id="signup-password"
            name="password"
            autoComplete="new-password"
            minLength="8"
            required
          />

          <label className="auth-label" htmlFor="signup-password-confirmation">
            Powtórz hasło
          </label>
          <input
            className="auth-input"
            type="password"
            id="signup-password-confirmation"
            name="passwordConfirmation"
            autoComplete="new-password"
            minLength="8"
            required
          />

          <button className="auth-submit" type="submit" disabled={submitting}>
            Zarejestruj się
          </button>
        </form>

        {message && (
          <p className="auth-message" role="status">
            {message}
          </p>
        )}

        <p className="auth-switch">
          Masz już konto? <Link to="/login">Zaloguj się</Link>
        </p>
      </section>
    </main>
  );
}
