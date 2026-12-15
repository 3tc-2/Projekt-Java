import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { ApiError } from "../api/api.js";
import { useAuth } from "../context/AuthContext.jsx";
import "../styles/auth.css";

export default function Login() {
  const [message, setMessage] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const { user, login } = useAuth();
  const navigate = useNavigate();

  // Zalogowany użytkownik nie ma po co oglądać formularza logowania.
  if (user) {
    return <Navigate to="/" replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);
    const loginName = String(formData.get("login")).trim();
    const password = String(formData.get("password"));

    setSubmitting(true);
    setMessage("");

    try {
      await login(loginName, password);
      navigate("/");
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        setMessage("Nieprawidłowy login lub hasło.");
      } else {
        setMessage(error.message);
      }
      setSubmitting(false);
    }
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
          <label className="auth-label" htmlFor="login-login">
            Login
          </label>
          <input
            className="auth-input"
            type="text"
            id="login-login"
            name="login"
            autoComplete="username"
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

          <button className="auth-submit" type="submit" disabled={submitting}>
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
