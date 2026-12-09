import { useState } from "react";
import { Link } from "react-router-dom";
import "./auth.css";

export default function Login() {
  const [message, setMessage] = useState("");

  function handleSubmit(event) {
    event.preventDefault();
    setMessage("Logowanie nie jest jeszcze połączone z serwerem.");
  }

  return (
    <main className="auth-page">
      <section className="auth-card" aria-labelledby="login-title">
        <Link className="auth-brand" to="/">
          WIŚNIET
        </Link>
        <h1 className="auth-title" id="login-title">
          Zaloguj się
        </h1>
        <p className="auth-description">
          Zaloguj się, aby przejść do swojego konta.
        </p>

        <form className="auth-form" onSubmit={handleSubmit}>
          <label className="auth-label" htmlFor="login-email">
            Adres e-mail
          </label>
          <input
            className="auth-input"
            type="email"
            id="login-email"
            name="email"
            autoComplete="email"
            required
          />

          <label className="auth-label" htmlFor="login-password">
            Hasło
          </label>
          <input
            className="auth-input"
            type="password"
            id="login-password"
            name="password"
            autoComplete="current-password"
            required
          />

          <button className="auth-submit" type="submit">
            Zaloguj się
          </button>
        </form>

        {message && (
          <p className="auth-message" role="status">
            {message}
          </p>
        )}

        <p className="auth-switch">
          Nie masz konta? <Link to="/signup">Zarejestruj się</Link>
        </p>
      </section>
    </main>
  );
}
