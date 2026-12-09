package com.example.demoemptyactivity.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.nav.BottomNav;
import com.example.demoemptyactivity.notifications.NotificationHelper;
import com.example.demoemptyactivity.shop.Product;
import com.example.demoemptyactivity.shop.ProductActivity;

public class CartActivity extends AppCompatActivity {

    private CartAdapter adapter;
    private TextView emptyText, textTotal, textCount;
    private Button btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        emptyText = findViewById(R.id.emptyText);
        textTotal = findViewById(R.id.textTotal);
        textCount = findViewById(R.id.textCount);
        btnCheckout = findViewById(R.id.btnCheckout);

        RecyclerView list = findViewById(R.id.cartList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, new CartAdapter.Listener() {
            @Override
            public void onOpen(Product product) {
                Intent intent = new Intent(CartActivity.this, ProductActivity.class);
                intent.putExtra("product_id", product.id);
                startActivity(intent);
            }

            @Override
            public void onPlus(Product product) {
                CartStore.add(CartActivity.this, product.id);
                refresh();
            }

            @Override
            public void onMinus(Product product) {
                CartStore.decrease(CartActivity.this, product.id);
                refresh();
            }

            @Override
            public void onRemove(Product product) {
                CartStore.remove(CartActivity.this, product.id);
                refresh();
            }
        });
        list.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnCheckout.setOnClickListener(v -> confirmCheckout());

        BottomNav.bind(this, BottomNav.Tab.CART, null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<CartAdapter.Row> rows = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : CartStore.getItems(this).entrySet()) {
            Product p = Product.findById(e.getKey());
            if (p != null) rows.add(new CartAdapter.Row(p, e.getValue()));
        }
        adapter.setItems(rows);

        textCount.setText(CartStore.count(this) + " szt.");
        textTotal.setText(CartStore.total(this) + " zł");

        boolean empty = rows.isEmpty();
        emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnCheckout.setEnabled(!empty);
        btnCheckout.setAlpha(empty ? 0.4f : 1f);

        BottomNav.updateBadges(this);
    }

    private void confirmCheckout() {
        int count = CartStore.count(this);
        int total = CartStore.total(this);
        if (count == 0) return;

        new AlertDialog.Builder(this)
                .setTitle("Zamów")
                .setMessage("Zamówić " + count + " szt. za " + total + " zł?")
                .setPositiveButton("Zamów", (dialog, which) -> {
                    NotificationHelper.orderPlaced(this, count, total);
                    CartStore.clear(this);
                    Toast.makeText(this, "Zamówienie złożone!", Toast.LENGTH_LONG).show();
                    refresh();
                })
                .setNegativeButton("Anuluj", null)
                .show();
    }
}
