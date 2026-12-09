package com.example.demoemptyactivity.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.auth.MainActivity;
import com.example.demoemptyactivity.auth.UserStore;
import com.example.demoemptyactivity.cart.CartActivity;
import com.example.demoemptyactivity.cart.CartStore;
import com.example.demoemptyactivity.nav.BottomNav;
import com.example.demoemptyactivity.net.ApiClient;
import com.example.demoemptyactivity.net.AuthApi;
import com.example.demoemptyactivity.notifications.NotificationStore;
import com.example.demoemptyactivity.notifications.NotificationsActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView textAvatar, textName, textLogin, textEmail, textFavCount, textCartCount, textNotiCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        textAvatar = findViewById(R.id.textAvatar);
        textName = findViewById(R.id.textName);
        textLogin = findViewById(R.id.textLogin);
        textEmail = findViewById(R.id.textEmail);
        textFavCount = findViewById(R.id.textFavCount);
        textCartCount = findViewById(R.id.textCartCount);
        textNotiCount = findViewById(R.id.textNotiCount);

        findViewById(R.id.cardFav).setOnClickListener(v -> BottomNav.openShop(this, true));
        findViewById(R.id.cardCart).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.cardNoti).setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        BottomNav.bind(this, BottomNav.Tab.PROFILE, null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String login = UserStore.getCurrentUser(this);
        if (login == null) {
            goToLogin();
            return;
        }
        showProfile(login);

        // Odśwież dane z backendu (GET /api/auth/me); 401 = sesja wygasła
        AuthApi.loadProfile(this, (ok, message) -> runOnUiThread(() -> {
            if (isFinishing()) return;
            if (ok) {
                String current = UserStore.getCurrentUser(this);
                if (current != null) showProfile(current);
            } else if ("Sesja wygasła".equals(message)) {
                ApiClient.forceLogin(this);
            }
        }));
    }

    private void showProfile(String login) {
        String name = UserStore.getName(this, login);

        textAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        textName.setText(name);
        textLogin.setText(login);
        textEmail.setText(UserStore.getEmail(this, login));

        textFavCount.setText(String.valueOf(UserStore.getFavorites(this).size()));
        textCartCount.setText(String.valueOf(CartStore.count(this)));
        textNotiCount.setText(String.valueOf(NotificationStore.getAll(this).size()));

        BottomNav.updateBadges(this);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Wyloguj")
                .setMessage("Na pewno chcesz się wylogować?")
                .setPositiveButton("Wyloguj", (dialog, which) -> {
                    AuthApi.logout(this, () -> runOnUiThread(this::goToLogin));
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
