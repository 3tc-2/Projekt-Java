package com.example.demoemptyactivity.nav;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.cart.CartActivity;
import com.example.demoemptyactivity.cart.CartStore;
import com.example.demoemptyactivity.notifications.NotificationStore;
import com.example.demoemptyactivity.notifications.NotificationsActivity;
import com.example.demoemptyactivity.profile.ProfileActivity;
import com.example.demoemptyactivity.shop.ShoppingActivity;

/**
 * Wspólny dolny pasek nawigacji (layout: view_bottom_nav).
 * Ekran sklepu (ShoppingActivity) jest "korzeniem" - pozostałe ekrany po przełączeniu
 * zamykają się, więc przycisk Wstecz zawsze wraca do sklepu.
 */
public final class BottomNav {

    public enum Tab { HOME, FAV, CART, NOTI, PROFILE }

    /** Implementowane tylko przez sklep, który sam obsługuje Start i Ulubione. */
    public interface ShopListener {
        void onHome();

        void onFav();
    }

    private static final int RED = Color.parseColor("#CC3D49");
    private static final int INACTIVE = Color.parseColor("#A58D8F");

    private BottomNav() {
    }

    public static void bind(Activity a, Tab active, ShopListener shop) {
        a.findViewById(R.id.navHome).setOnClickListener(v -> {
            if (shop != null) shop.onHome();
            else openShop(a, false);
        });
        a.findViewById(R.id.navFav).setOnClickListener(v -> {
            if (shop != null) shop.onFav();
            else openShop(a, true);
        });
        a.findViewById(R.id.navCart).setOnClickListener(v ->
                openOther(a, CartActivity.class, active == Tab.CART, shop != null));
        a.findViewById(R.id.navNoti).setOnClickListener(v ->
                openOther(a, NotificationsActivity.class, active == Tab.NOTI, shop != null));
        a.findViewById(R.id.navProfile).setOnClickListener(v ->
                openOther(a, ProfileActivity.class, active == Tab.PROFILE, shop != null));

        setActive(a, active);
        updateBadges(a);
    }

    public static void setActive(Activity a, Tab active) {
        tint(a, R.id.iconHome, R.id.labelHome, active == Tab.HOME);
        tint(a, R.id.iconFav, R.id.labelFav, active == Tab.FAV);
        tint(a, R.id.iconCart, R.id.labelCart, active == Tab.CART);
        tint(a, R.id.iconNoti, R.id.labelNoti, active == Tab.NOTI);
        tint(a, R.id.iconProfile, R.id.labelProfile, active == Tab.PROFILE);
    }

    public static void updateBadges(Activity a) {
        setBadge(a.findViewById(R.id.badgeCart), CartStore.count(a));
        setBadge(a.findViewById(R.id.badgeNoti), NotificationStore.unreadCount(a));
    }

    /** Wraca do sklepu (zamykając ekrany nad nim) i ewentualnie otwiera zakładkę Ulubione. */
    public static void openShop(Activity a, boolean favorites) {
        Intent intent = new Intent(a, ShoppingActivity.class);
        intent.putExtra(ShoppingActivity.EXTRA_FAVORITES, favorites);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        a.startActivity(intent);
        a.overridePendingTransition(0, 0);
    }

    private static void openOther(Activity a, Class<?> target, boolean alreadyHere, boolean fromShop) {
        if (alreadyHere) return;
        a.startActivity(new Intent(a, target));
        a.overridePendingTransition(0, 0);
        // Ze sklepu zostajemy "pod spodem"; z innych ekranów podmieniamy bieżący
        if (!fromShop) {
            a.finish();
            a.overridePendingTransition(0, 0);
        }
    }

    private static void tint(Activity a, int iconId, int labelId, boolean selected) {
        int color = selected ? RED : INACTIVE;
        ((ImageView) a.findViewById(iconId)).setColorFilter(color);
        ((TextView) a.findViewById(labelId)).setTextColor(color);
    }

    private static void setBadge(TextView badge, int count) {
        if (badge == null) return;
        if (count > 0) {
            badge.setText(count > 99 ? "99+" : String.valueOf(count));
            badge.setVisibility(View.VISIBLE);
        } else {
            badge.setVisibility(View.GONE);
        }
    }
}
