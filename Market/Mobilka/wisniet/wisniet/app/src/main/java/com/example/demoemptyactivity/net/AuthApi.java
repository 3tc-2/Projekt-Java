package com.example.demoemptyactivity.net;

import android.content.Context;

import com.example.demoemptyactivity.auth.UserStore;

import org.json.JSONException;
import org.json.JSONObject;

/** Logowanie, rejestracja i pobranie profilu z backendu. Wyniki na wątku tła! */
public class AuthApi {

    public interface Result {
        void done(boolean ok, String message);
    }

    private static final String NO_CONNECTION = "Brak połączenia z serwerem";

    public static void login(Context context, String login, String password, Result result) {
        Context app = context.getApplicationContext();
        JSONObject body = new JSONObject();
        try {
            body.put("login", login);
            body.put("haslo", password);
        } catch (JSONException ignored) {
        }

        ApiClient.post("/api/auth/login", body, (code, text, err) -> {
            if (err != null) {
                result.done(false, NO_CONNECTION);
                return;
            }
            if (code != 200) {
                String fallback = code == 401 ? "Nieprawidłowy login lub hasło"
                        : code == 429 ? "Zbyt wiele prób logowania. Spróbuj później."
                        : "Błąd logowania (" + code + ")";
                result.done(false, ApiClient.errorMessage(text, fallback));
                return;
            }
            ApiClient.resetCsrf(); // po zalogowaniu pobieramy świeży token
            loadProfile(app, result);
        });
    }

    /** GET /api/auth/me - sprawdza sesję i zapisuje dane profilu lokalnie. */
    public static void loadProfile(Context context, Result result) {
        Context app = context.getApplicationContext();
        ApiClient.get("/api/auth/me", (code, text, err) -> {
            if (err != null) {
                result.done(false, NO_CONNECTION);
                return;
            }
            if (code == 401) {
                result.done(false, "Sesja wygasła");
                return;
            }
            if (code != 200) {
                result.done(false, "Błąd serwera (" + code + ")");
                return;
            }
            try {
                JSONObject o = new JSONObject(text);
                UserStore.setProfile(app,
                        o.getString("login"),
                        o.optString("imie", ""),
                        o.optString("nazwisko", ""),
                        o.optString("email", ""));
                result.done(true, null);
            } catch (JSONException e) {
                result.done(false, "Nieprawidłowa odpowiedź serwera");
            }
        });
    }

    /** POST /api/auth/register (rejestracja NIE loguje - po sukcesie wywołaj login). */
    public static void register(String imie, String nazwisko, String login,
                                String password, String email, Result result) {
        JSONObject body = new JSONObject();
        try {
            body.put("imie", imie);
            body.put("nazwisko", nazwisko);
            body.put("login", login);
            body.put("haslo", password);
            body.put("email", email);
        } catch (JSONException ignored) {
        }

        ApiClient.post("/api/auth/register", body, (code, text, err) -> {
            if (err != null) {
                result.done(false, NO_CONNECTION);
            } else if (code == 201) {
                result.done(true, null);
            } else {
                result.done(false, ApiClient.errorMessage(text, "Rejestracja nie powiodła się (" + code + ")"));
            }
        });
    }

    /** POST /api/auth/logout - lokalnie wylogowujemy zawsze, nawet bez sieci. */
    public static void logout(Context context, Runnable afterLogout) {
        Context app = context.getApplicationContext();
        ApiClient.post("/api/auth/logout", null, (code, text, err) -> {
            ApiClient.clearSession();
            UserStore.logout(app);
            afterLogout.run();
        });
    }
}
