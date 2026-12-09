package com.example.demoemptyactivity.net;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;

/**
 * Przechowuje ciasteczko sesji (JSESSIONID) z backendu, także po restarcie aplikacji.
 * To odpowiednik "credentials: include" z przeglądarki.
 */
public class PersistentCookieJar implements CookieJar {

    private static final String PREFS = "wisniet_cookies";

    private final SharedPreferences prefs;
    private final Map<String, Cookie> store = new ConcurrentHashMap<>();

    public PersistentCookieJar(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            String raw = String.valueOf(e.getValue());
            int nl = raw.indexOf('\n');
            if (nl < 0) continue;
            store.put(e.getKey(), new Cookie.Builder()
                    .name(e.getKey())
                    .value(raw.substring(nl + 1))
                    .hostOnlyDomain(raw.substring(0, nl))
                    .path("/")
                    .httpOnly()
                    .build());
        }
    }

    @Override
    public synchronized void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
        SharedPreferences.Editor ed = prefs.edit();
        for (Cookie c : cookies) {
            if (c.expiresAt() < System.currentTimeMillis()) {
                // serwer usunął ciasteczko (np. po wylogowaniu)
                store.remove(c.name());
                ed.remove(c.name());
            } else {
                store.put(c.name(), c);
                ed.putString(c.name(), c.domain() + "\n" + c.value());
            }
        }
        ed.apply();
    }

    @Override
    public synchronized List<Cookie> loadForRequest(HttpUrl url) {
        List<Cookie> result = new ArrayList<>();
        for (Cookie c : store.values()) {
            if (c.matches(url)) result.add(c);
        }
        return result;
    }

    public synchronized void clear() {
        store.clear();
        prefs.edit().clear().apply();
    }
}
