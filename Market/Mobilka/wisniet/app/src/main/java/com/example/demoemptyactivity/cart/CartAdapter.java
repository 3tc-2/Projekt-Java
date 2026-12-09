package com.example.demoemptyactivity.cart;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import com.example.demoemptyactivity.R;
import com.example.demoemptyactivity.shop.Product;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {

    public static class Row {
        public final Product product;
        public final int qty;

        public Row(Product product, int qty) {
            this.product = product;
            this.qty = qty;
        }
    }

    public interface Listener {
        void onOpen(Product product);

        void onPlus(Product product);

        void onMinus(Product product);

        void onRemove(Product product);
    }

    private final Context context;
    private final Listener listener;
    private List<Row> items = new ArrayList<>();

    public CartAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<Row> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Row row = items.get(position);
        Product p = row.product;

        h.title.setText(p.title);
        h.meta.setText(p.metaText());
        h.price.setText((p.price * row.qty) + " zł");
        h.qty.setText(String.valueOf(row.qty));

        int res = p.imageRes(context);
        if (res != 0) {
            h.img.setImageResource(res);
            h.img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            h.img.setPadding(0, 0, 0, 0);
            h.img.setAlpha(1f);
        } else {
            int pad = (int) (8 * context.getResources().getDisplayMetrics().density);
            h.img.setImageResource(R.drawable.tlo_wisnia);
            h.img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            h.img.setPadding(pad, pad, pad, pad);
            h.img.setAlpha(0.7f);
        }

        h.itemView.setOnClickListener(v -> listener.onOpen(p));
        h.plus.setOnClickListener(v -> listener.onPlus(p));
        h.minus.setOnClickListener(v -> listener.onMinus(p));
        h.remove.setOnClickListener(v -> listener.onRemove(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        ImageView img, remove;
        TextView title, meta, price, qty, minus, plus;

        Holder(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgProduct);
            remove = v.findViewById(R.id.btnRemove);
            title = v.findViewById(R.id.textTitle);
            meta = v.findViewById(R.id.textMeta);
            price = v.findViewById(R.id.textPrice);
            qty = v.findViewById(R.id.textQty);
            minus = v.findViewById(R.id.btnMinus);
            plus = v.findViewById(R.id.btnPlus);
        }
    }
}
