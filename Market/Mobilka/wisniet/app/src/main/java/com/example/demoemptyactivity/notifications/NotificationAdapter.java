package com.example.demoemptyactivity.notifications;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import com.example.demoemptyactivity.R;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.Holder> {

    private final Context context;
    private List<NotificationStore.Item> items = new ArrayList<>();

    public NotificationAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<NotificationStore.Item> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        NotificationStore.Item n = items.get(position);
        h.title.setText(n.title);
        h.message.setText(n.message);
        h.time.setText(DateUtils.getRelativeTimeSpanString(
                n.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
        h.dot.setVisibility(n.read ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        View dot;
        TextView title, message, time;

        Holder(@NonNull View v) {
            super(v);
            dot = v.findViewById(R.id.dotUnread);
            title = v.findViewById(R.id.textTitle);
            message = v.findViewById(R.id.textMessage);
            time = v.findViewById(R.id.textTime);
        }
    }
}
