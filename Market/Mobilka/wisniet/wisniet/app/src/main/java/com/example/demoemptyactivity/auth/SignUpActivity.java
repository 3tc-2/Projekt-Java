package com.example.demoemptyactivity.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.net.AuthApi;
import com.example.demoemptyactivity.shop.ShoppingActivity;

public class SignUpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        EditText imieText = findViewById(R.id.inputImie);
        EditText nazwiskoText = findViewById(R.id.inputNazwisko);
        EditText emailText = findViewById(R.id.inputEmail);
        EditText loginText = findViewById(R.id.inputLogin2);
        EditText passwordText = findViewById(R.id.inputPassword2);
        Button signUpButton = findViewById(R.id.submitButton3);
        ImageView backButton = findViewById(R.id.backButton);

        signUpButton.setOnClickListener(view -> {
            boolean hasEmpty = false;
            hasEmpty |= isEmpty(imieText, "Wpisz imię");
            hasEmpty |= isEmpty(nazwiskoText, "Wpisz nazwisko");
            hasEmpty |= isEmpty(emailText, "Wpisz e-mail");
            hasEmpty |= isEmpty(loginText, "Wpisz login");
            hasEmpty |= isEmpty(passwordText, "Wpisz hasło");
            if (hasEmpty) {
                return;
            }

            String imie = imieText.getText().toString().trim();
            String nazwisko = nazwiskoText.getText().toString().trim();
            String email = emailText.getText().toString().trim();
            String login = loginText.getText().toString().trim();
            String password = passwordText.getText().toString();

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailText.setError("Niepoprawny adres e-mail");
                return;
            }
            if (login.length() < 3 || login.length() > 50
                    || !login.matches("[a-zA-Z0-9._-]+")) {
                loginText.setError("Login: 3–50 znaków (litery, cyfry, . _ -)");
                return;
            }
            if (password.length() < 8) {
                passwordText.setError("Hasło musi mieć min. 8 znaków");
                return;
            }

            signUpButton.setEnabled(false);
            AuthApi.register(imie, nazwisko, login, password, email, (ok, message) -> {
                if (!ok) {
                    runOnUiThread(() -> {
                        signUpButton.setEnabled(true);
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    });
                    return;
                }
                // Rejestracja nie loguje automatycznie - logujemy osobnym wywołaniem.
                AuthApi.login(this, login, password, (loggedIn, msg) -> runOnUiThread(() -> {
                    if (isFinishing()) return;
                    if (loggedIn) {
                        Toast.makeText(this, "Konto utworzone!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignUpActivity.this, ShoppingActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "Konto utworzone. Zaloguj się.", Toast.LENGTH_LONG).show();
                        finish();
                    }
                }));
            });
        });

        backButton.setOnClickListener(view -> finish());
    }

    private boolean isEmpty(EditText field, String message) {
        if (field.getText().toString().trim().isEmpty()) {
            field.setError(message);
            return true;
        }
        return false;
    }
}