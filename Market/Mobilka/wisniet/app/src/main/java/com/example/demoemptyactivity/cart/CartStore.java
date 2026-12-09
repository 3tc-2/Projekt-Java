package com.example.demoemptyactivity.cart;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.demoemptyactivity.auth.UserStore;
import com.example.demoemptyactivity.shop.Product;

public class CartStore {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("wisniet_prefs", Context.MODE_PRIVATE);
    }

    private static String key(Context c) {
        return "cart_" + UserStore.getCurrentUser(c);
    }

    // id produktu -> ilość
    public static Map<Integer, Integer> getItems(Context c) {
        Map<Integer, Integer> items = new LinkedHashMap<>();
        String raw = prefs(c).getString(key(c), "");
        if (raw == null || raw.isEmpty()) {
            return items;
        }
        for (String part : raw.split(";")) {
            String[] kv = part.split(":");
            if (kv.length != 2) continue;
            try {
                int id = Integer.parseInt(kv[0]);
                int qty = Integer.parseInt(kv[1]);
                if (qty > 0) items.put(id, qty);
            } catch (NumberFormatException ignored) {
            }
        }
        return items;
    }

    private static void save(Context c, Map<Integer, Integer> items) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> e : items.entrySet()) {
            if (sb.length() > 0) sb.append(";");
            sb.append(e.getKey()).append(":").append(e.getValue());
        }
        prefs(c).edit().putString(key(c), sb.toString()).apply();
    }

    public static void add(Context c, int productId) {
        Map<Integer, Integer> items = getItems(c);
        Integer current = items.get(productId);
        items.put(productId, current == null ? 1 : current + 1);
        save(c, items);
    }

    public static void decrease(Context c, int productId) {
        Map<Integer, Integer> items = getItems(c);
        Integer current = items.get(productId);
        if (current == null) return;
        if (current <= 1) {
            items.remove(productId);
        } else {
            items.put(productId, current - 1);
        }
        save(c, items);
    }

    public static void remove(Context c, int productId) {
        Map<Integer, Integer> items = getItems(c);
        items.remove(productId);
        save(c, items);
    }

    public static void clear(Context c) {
        prefs(c).edit().remove(key(c)).apply();
    }

    // Łączna liczba sztuk
    public static int count(Context c) {
        int n = 0;
        for (int qty : getItems(c).values()) {
            n += qty;
        }
        return n;
    }

    // Łączna cena w zł
    public static int total(Context c) {
        int sum = 0;
        for (Map.Entry<Integer, Integer> e : getItems(c).entrySet()) {
            Product p = Product.findById(e.getKey());
            if (p != null) sum += p.price * e.getValue();
        }
        return sum;
    }
}
