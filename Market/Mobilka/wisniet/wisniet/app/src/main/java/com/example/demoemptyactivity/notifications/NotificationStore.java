package com.example.demoemptyactivity.notifications;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import com.example.demoemptyactivity.auth.UserStore;

public class NotificationStore {

    public static class Item {
        public final String title;
        public final String message;
        public final long time;
        public final boolean read;

        public Item(String title, String message, long time, boolean read) {
            this.title = title;
            this.message = message;
            this.time = time;
            this.read = read;
        }
    }

    private static final int MAX = 50;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("wisniet_prefs", Context.MODE_PRIVATE);
    }

    private static String key(String login) {
        return "noti_" + login;
    }

    private static JSONArray load(Context c, String login) {
        try {
            return new JSONArray(prefs(c).getString(key(login), "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    // Dodaje nowe powiadomienie na początek listy
    public static void add(Context c, String login, String title, String message) {
        JSONArray old = load(c, login);
        JSONArray out = new JSONArray();
        try {
            JSONObject o = new JSONObject();
            o.put("t", title);
            o.put("m", message);
            o.put("time", System.currentTimeMillis());
            o.put("r", false);
            out.put(o);
            for (int i = 0; i < old.length() && i < MAX - 1; i++) {
                out.put(old.get(i));
            }
            prefs(c).edit().putString(key(login), out.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    // Powiadomienia aktualnego użytkownika, najnowsze pierwsze
    public static List<Item> getAll(Context c) {
        List<Item> list = new ArrayList<>();
        String login = UserStore.getCurrentUser(c);
        if (login == null) return list;
        JSONArray arr = load(c, login);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            list.add(new Item(o.optString("t"), o.optString("m"),
                    o.optLong("time"), o.optBoolean("r")));
        }
        return list;
    }

    public static int unreadCount(Context c) {
        int n = 0;
        for (Item item : getAll(c)) {
            if (!item.read) n++;
        }
        return n;
    }

    public static void markAllRead(Context c) {
        String login = UserStore.getCurrentUser(c);
        if (login == null) return;
        JSONArray arr = load(c, login);
        try {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) o.put("r", true);
            }
            prefs(c).edit().putString(key(login), arr.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    public static void clear(Context c) {
        String login = UserStore.getCurrentUser(c);
        if (login == null) return;
        prefs(c).edit().remove(key(login)).apply();
    }
}
