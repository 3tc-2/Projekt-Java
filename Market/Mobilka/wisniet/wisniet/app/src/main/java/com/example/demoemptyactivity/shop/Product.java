package com.example.demoemptyactivity.shop;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Produkt = ogłoszenie z backendu (GET /api/offers).
 * Backend zwraca: id, title, description, price, kategory, user_id.
 * Pól size / brand / seller(nazwa) backend nie ma - zostają wartości domyślne.
 * Pobrane ogłoszenia są cache'owane (pamięć + SharedPreferences), żeby koszyk
 * i ulubione działały po restarcie aplikacji.
 */
public class Product {
    public final int id;
    public final String title;
    public final int price;
    public final String size;
    public final String brand;
    public final String category;
    public final String description;
    public final String seller;
    public final long userId;

    public Product(int id, String title, int price, String size, String brand,
                   String category, String description, String seller, long userId) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.size = size;
        this.brand = brand;
        this.category = category;
        this.description = description;
        this.seller = seller;
        this.userId = userId;
    }

    public String priceText() {
        return price + " zł";
    }

    /** Podpis pod tytułem na liście: "rozmiar · marka", a gdy ich brak - kategoria. */
    public String metaText() {
        boolean hasSize = !size.isEmpty() && !size.equals("-");
        boolean hasBrand = !brand.isEmpty();
        if (hasSize && hasBrand) return size + " · " + brand;
        if (hasBrand) return brand;
        if (hasSize) return size;
        return category;
    }

    /** Podpis na ekranie szczegółów (z kategorią). */
    public String detailText() {
        String meta = metaText();
        if (meta.equals(category) || category.isEmpty()) return meta;
        return meta + " · " + category;
    }

    // Szuka zdjęcia produkt_<id> w drawable (np. produkt_1.png). Zwraca 0, jeśli go nie ma.
    public int imageRes(Context c) {
        return c.getResources().getIdentifier("produkt_" + id, "drawable", c.getPackageName());
    }

    // ---------- JSON ----------

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }

    public static Product fromJson(JSONObject o) throws JSONException {
        long userId = o.isNull("user_id") ? 0 : o.optLong("user_id", 0);
        return new Product(
                (int) o.getLong("id"),
                str(o, "title"),
                (int) Math.round(o.optDouble("price", 0)),
                "-",
                "",
                str(o, "kategory"),
                str(o, "description"),
                userId > 0 ? "użytkownik #" + userId : "-",
                userId);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("title", title);
        o.put("description", description);
        o.put("price", price);
        o.put("kategory", category);
        o.put("user_id", userId);
        return o;
    }

    // ---------- cache ----------

    private static final String PREFS = "wisniet_prefs";
    private static final String KEY_CACHE = "product_cache";

    private static final Map<Integer, Product> CACHE = new LinkedHashMap<>();
    private static Context appContext;

    /** Wywołaj raz w Application.onCreate(). */
    public static synchronized void attach(Context context) {
        appContext = context.getApplicationContext();
        CACHE.clear();
        String raw = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_CACHE, "");
        if (raw == null || raw.isEmpty()) return;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                Product p = fromJson(arr.getJSONObject(i));
                CACHE.put(p.id, p);
            }
        } catch (JSONException ignored) {
        }
    }

    private static void persist() {
        if (appContext == null) return;
        try {
            JSONArray arr = new JSONArray();
            for (Product p : CACHE.values()) arr.put(p.toJson());
            appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_CACHE, arr.toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    /** Parsuje odpowiedź GET /api/offers (tablica JSON), zapisuje w cache i zwraca listę. */
    public static synchronized List<Product> parseList(String body) throws JSONException {
        JSONArray arr = new JSONArray(body);
        List<Product> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            Product p = fromJson(arr.getJSONObject(i));
            list.add(p);
            CACHE.put(p.id, p);
        }
        persist();
        return list;
    }

    public static synchronized Product findById(int id) {
        return CACHE.get(id);
    }
}
