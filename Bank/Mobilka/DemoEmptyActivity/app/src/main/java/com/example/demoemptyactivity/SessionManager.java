package com.example.demoemptyactivity;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieHandler;
public class SessionManager {
    private static SessionManager instance;
    private final CookieManager cookieManager;
    private SessionManager() {
        cookieManager = new CookieManager(
                null,
                CookiePolicy.ACCEPT_ALL
        );
        CookieHandler.setDefault(cookieManager);
    }
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    public void clearSession() {
        cookieManager.getCookieStore().removeAll();
    }
}
