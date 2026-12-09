package com.example.demoemptyactivity;

import android.app.Application;

import com.example.demoemptyactivity.net.ApiClient;
import com.example.demoemptyactivity.shop.Product;

public class WisnietApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init(this);
        Product.attach(this);
    }
}
