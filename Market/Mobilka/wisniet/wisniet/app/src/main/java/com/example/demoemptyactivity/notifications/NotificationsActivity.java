package com.example.demoemptyactivity.notifications;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.nav.BottomNav;

public class NotificationsActivity extends AppCompatActivity {

    private NotificationAdapter adapter;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notifications);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        emptyText = findViewById(R.id.emptyText);

        RecyclerView list = findViewById(R.id.notificationList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this);
        list.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            NotificationStore.clear(this);
            show(new ArrayList<>());
            BottomNav.updateBadges(this);
        });

        BottomNav.bind(this, BottomNav.Tab.NOTI, null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Najpierw pokazujemy listę (z kropkami nieprzeczytanych), potem oznaczamy jako przeczytane
        show(NotificationStore.getAll(this));
        NotificationStore.markAllRead(this);
        BottomNav.updateBadges(this);
    }

    private void show(List<NotificationStore.Item> items) {
        adapter.setItems(items);
        emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
