package com.example.demoemptyactivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void login(View view) {
        TextView etResponse = findViewById(R.id.message);
        EditText etClientNumOrPesel = findViewById(R.id.numerKlientaLubPesel);
        EditText etPassword = findViewById(R.id.password);

        String clientNum = etClientNumOrPesel.getText().toString();
        String password = etPassword.getText().toString();

        String url = "http://192.168.0.195:8080/login";
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("login", clientNum);
            requestBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                response -> {
                    try {
                        String resp = response.getString("message").trim();
                        etResponse.setText(resp);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        etResponse.setText(e.toString().trim());
                    }
                },
                error -> {
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            String errorResponse = new String(error.networkResponse.data, java.nio.charset.StandardCharsets.UTF_8);
                            JSONObject jsonObject = new JSONObject(errorResponse);
                            String errorMsg = jsonObject.getString("error").trim();
                            etResponse.setText(errorMsg);
                        } catch (Exception e) {
                            etResponse.setText("Błąd serwera: " + error.networkResponse.statusCode);
                        }
                    } else {
                        etResponse.setText("Brak połączenia z serwerem: " + error.toString());
                    }
                }
        );

        queue.add(request);
    }

    public void goToMyProfile(View view) {
        LoginPage.this.startActivity(new Intent(this, MyProfilePage.class));
    }
}
