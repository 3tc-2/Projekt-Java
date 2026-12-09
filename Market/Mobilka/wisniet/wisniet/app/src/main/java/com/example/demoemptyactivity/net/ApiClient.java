package com.example.demoemptyactivity.net;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.demoemptyactivity.BuildConfig;
import com.example.demoemptyactivity.auth.MainActivity;
import com.example.demoemptyactivity.auth.UserStore;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Klient HTTP do backendu Market.
 * - sesja: ciasteczko JSESSIONID (PersistentCookieJar),
 * - CSRF: nagłówek X-CSRF-TOKEN dodawany automatycznie do POST/PUT/PATCH/DELETE.
 *
 * Callbacki są wywoływane NA WĄTKU TŁA - zmiany widoków rób w runOnUiThread().
 */
public class ApiClient {

    public interface Callback {
        /** code = kod HTTP albo -1 przy błędzie sieci (wtedy error != null). */
        void onResult(int code, String body, IOException error);
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static OkHttpClient client;
    private static PersistentCookieJar cookieJar;
    private static volatile String csrfToken;

    public static synchronized void init(Context context) {
        if (client != null) return;
        cookieJar = new PersistentCookieJar(context.getApplicationContext());
        client = new OkHttpClient.Builder()
                .cookieJar(cookieJar)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request req = chain.request();
                    String method = req.method();
                    if (method.equals("GET") || method.equals("HEAD")) {
                        return chain.proceed(req);
                    }
                    String token = csrfToken != null ? csrfToken : fetchCsrf();
                    Response resp = chain.proceed(
                            req.newBuilder().header("X-CSRF-TOKEN", token).build());
                    if (resp.code() == 403) {
                        // token przestarzały - następne żądanie pobierze nowy
                        csrfToken = null;
                    }
                    return resp;
                })
                .build();
    }

    private static synchronized String fetchCsrf() throws IOException {
        Request r = new Request.Builder()
                .url(BuildConfig.API_BASE_URL + "/api/auth/csrf")
                .build();
        try (Response resp = client.newCall(r).execute()) {
            if (resp.body() == null) throw new IOException("Pusta odpowiedź CSRF");
            csrfToken = new JSONObject(resp.body().string()).getString("token");
            return csrfToken;
        } catch (JSONException e) {
            throw new IOException("Nieprawidłowa odpowiedź CSRF", e);
        }
    }

    /** Wywołaj po zalogowaniu i po wylogowaniu - wymusza pobranie nowego tokenu. */
    public static void resetCsrf() {
        csrfToken = null;
    }

    /** Usuwa lokalną sesję (ciasteczko + token). */
    public static void clearSession() {
        csrfToken = null;
        if (cookieJar != null) cookieJar.clear();
    }

    public static void get(String path, Callback cb) {
        send(new Request.Builder().url(BuildConfig.API_BASE_URL + path).build(), cb);
    }

    public static void post(String path, JSONObject body, Callback cb) {
        send(new Request.Builder()
                .url(BuildConfig.API_BASE_URL + path)
                .post(json(body))
                .build(), cb);
    }

    public static void put(String path, JSONObject body, Callback cb) {
        send(new Request.Builder()
                .url(BuildConfig.API_BASE_URL + path)
                .put(json(body))
                .build(), cb);
    }

    public static void delete(String path, Callback cb) {
        send(new Request.Builder()
                .url(BuildConfig.API_BASE_URL + path)
                .delete()
                .build(), cb);
    }

    private static RequestBody json(JSONObject body) {
        return RequestBody.create(body == null ? "{}" : body.toString(), JSON);
    }

    private static void send(Request request, Callback cb) {
        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                cb.onResult(-1, null, e);
            }

            @Override
            public void onResponse(Call call, Response response) {
                try (Response r = response) {
                    String text = r.body() != null ? r.body().string() : "";
                    cb.onResult(r.code(), text, null);
                } catch (IOException e) {
                    cb.onResult(-1, null, e);
                }
            }
        });
    }

    /** Wyciąga pole "error" z odpowiedzi {"error":"..."}; w razie braku zwraca fallback. */
    public static String errorMessage(String body, String fallback) {
        if (body == null || body.isEmpty()) return fallback;
        try {
            String msg = new JSONObject(body).optString("error", "");
            return msg.isEmpty() ? fallback : msg;
        } catch (JSONException e) {
            return fallback;
        }
    }

    /** Sesja wygasła / brak logowania: czyścimy dane i wracamy do ekranu logowania. */
    public static void forceLogin(Context context) {
        clearSession();
        UserStore.logout(context);
        Toast.makeText(context, "Sesja wygasła. Zaloguj się ponownie.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
