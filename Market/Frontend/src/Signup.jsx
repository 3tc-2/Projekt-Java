import { useState } from "react";
import { Link } from "react-router-dom";
import "./auth.css";

export default function Signup() {
  const [message, setMessage] = useState("");

  function handleSubmit(event) {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);
    const password = formData.get("password");
    const passwordConfirmation = formData.get("passwordConfirmation");

    if (password !== passwordConfirmation) {
      setMessage("Podane hasła nie są takie same.");
      return;
    }

    setMessage("Rejestracja nie jest jeszcze połączona z serwerem.");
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

          <button className="auth-submit" type="submit">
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
