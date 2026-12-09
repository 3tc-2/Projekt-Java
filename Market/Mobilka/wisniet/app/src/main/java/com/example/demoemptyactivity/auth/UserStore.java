package com.example.demoemptyactivity.auth;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Lokalny stan użytkownika. Logowanie i hasła obsługuje backend (sesja JSESSIONID),
 * tutaj trzymamy tylko: login zalogowanej osoby, jej dane profilu (cache do wyświetlania)
 * oraz ulubione (backend nie ma jeszcze takiego endpointu).
 */
public class UserStore {
    private static final String PREFS = "wisniet_prefs";
    private static final String KEY_CURRENT = "current_user";

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(String login) {
        return "user_" + login.toLowerCase();
    }

    /** Zapisuje dane z GET /api/auth/me i ustawia bieżącego użytkownika. */
    public static void setProfile(Context c, String login, String imie, String nazwisko, String email) {
        String name = (imie + " " + nazwisko).trim();
        String k = key(login);
        prefs(c).edit()
                .putString(KEY_CURRENT, login.toLowerCase())
                .putString(k + "_name", name)
                .putString(k + "_email", email)
                .apply();
    }

    public static String getCurrentUser(Context c) {
        return prefs(c).getString(KEY_CURRENT, null);
    }

    public static void logout(Context c) {
        prefs(c).edit().remove(KEY_CURRENT).apply();
    }

    public static String getName(Context c, String login) {
        return prefs(c).getString(key(login) + "_name", "Użytkownik");
    }

    public static String getEmail(Context c, String login) {
        return prefs(c).getString(key(login) + "_email", "-");
    }

    public static Set<String> getFavorites(Context c) {
        return new HashSet<>(prefs(c).getStringSet("fav_" + getCurrentUser(c), new HashSet<>()));
    }

    public static boolean isFavorite(Context c, int productId) {
        return getFavorites(c).contains(String.valueOf(productId));
    }

    // Zwraca true, jeśli produkt jest teraz w ulubionych
    public static boolean toggleFavorite(Context c, int productId) {
        Set<String> favs = getFavorites(c);
        String id = String.valueOf(productId);
        boolean nowFavorite;
        if (favs.contains(id)) {
            favs.remove(id);
            nowFavorite = false;
        } else {
            favs.add(id);
            nowFavorite = true;
        }
        prefs(c).edit().putStringSet("fav_" + getCurrentUser(c), favs).apply();
        return nowFavorite;
    }
}
