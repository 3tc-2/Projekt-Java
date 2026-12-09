package com.example.demoemptyactivity.shop;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.auth.UserStore;
import com.example.demoemptyactivity.nav.BottomNav;

public class ShoppingActivity extends AppCompatActivity {

    public static final String EXTRA_FAVORITES = "show_favorites";

    private static final String[] CATEGORIES =
            {"Wszystko", "Kobiety", "Mężczyźni", "Dzieci", "Elektronika", "Dom"};

    private static final int TEXT = Color.parseColor("#D9D9D9");

    private ProductAdapter adapter;
    private LinearLayout chipContainer;
    private TextView sectionTitle, emptyText;

    private String category = "Wszystko";
    private String query = "";
    private boolean showFavorites = false;

    // Prośba o zgodę na powiadomienia (Android 13+)
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shopping);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        chipContainer = findViewById(R.id.chipContainer);
        sectionTitle = findViewById(R.id.sectionTitle);
        emptyText = findViewById(R.id.emptyText);
        showFavorites = getIntent().getBooleanExtra(EXTRA_FAVORITES, false);

        RecyclerView productList = findViewById(R.id.productList);
        productList.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new ProductAdapter(this, new ProductAdapter.Listener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(ShoppingActivity.this, ProductActivity.class);
                intent.putExtra("product_id", product.id);
                startActivity(intent);
            }

            @Override
            public void onHeartClick(Product product) {
                UserStore.toggleFavorite(ShoppingActivity.this, product.id);
                refresh();
            }
        });
        productList.setAdapter(adapter);

        EditText inputSearch = findViewById(R.id.inputSearch);
        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase();
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        BottomNav.bind(this, showFavorites ? BottomNav.Tab.FAV : BottomNav.Tab.HOME,
                new BottomNav.ShopListener() {
                    @Override
                    public void onHome() {
                        showFavorites = false;
                        refresh();
                    }

                    @Override
                    public void onFav() {
                        showFavorites = true;
                        refresh();
                    }
                });

        buildChips();
        refresh();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showFavorites = intent.getBooleanExtra(EXTRA_FAVORITES, false);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            refresh();
        }
    }

    private void buildChips() {
        chipContainer.removeAllViews();
        float d = getResources().getDisplayMetrics().density;

        for (String cat : CATEGORIES) {
            boolean selected = cat.equals(category);

            TextView chip = new TextView(this);
            chip.setText(cat);
            chip.setTextSize(14);
            chip.setPadding((int) (16 * d), (int) (8 * d), (int) (16 * d), (int) (8 * d));
            chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
            chip.setTextColor(TEXT);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd((int) (8 * d));
            chip.setLayoutParams(lp);

            chip.setOnClickListener(v -> {
                category = cat;
                buildChips();
                refresh();
            });
            chipContainer.addView(chip);
        }
    }

    private void refresh() {
        Set<String> favs = UserStore.getFavorites(this);
        List<Product> result = new ArrayList<>();

        for (Product p : Product.all()) {
            if (showFavorites && !favs.contains(String.valueOf(p.id))) continue;
            if (!category.equals("Wszystko") && !p.category.equals(category)) continue;
            if (!query.isEmpty()
                    && !p.title.toLowerCase().contains(query)
                    && !p.brand.toLowerCase().contains(query)) continue;
            result.add(p);
        }

        adapter.setItems(result);
        sectionTitle.setText(showFavorites ? "Ulubione" : "Dla Ciebie");

        if (result.isEmpty()) {
            emptyText.setText(showFavorites && query.isEmpty() && category.equals("Wszystko")
                    ? "Nie masz jeszcze ulubionych.\nKliknij serduszko przy produkcie."
                    : "Brak wyników");
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setVisibility(View.GONE);
        }

        updateNav();
        BottomNav.updateBadges(this);
    }

    private void updateNav() {
        BottomNav.setActive(this, showFavorites ? BottomNav.Tab.FAV : BottomNav.Tab.HOME);
    }
}
