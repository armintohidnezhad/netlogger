package com.example.netregister.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.netregister.R;
import com.example.netregister.data.ConnectionEventEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ConnectionHistoryAdapter extends RecyclerView.Adapter<ConnectionHistoryAdapter.VH> {

    private final List<ConnectionEventEntity> items = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd  HH:mm:ss", Locale.getDefault());

    public void setItems(List<ConnectionEventEntity> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_connection_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ConnectionEventEntity e = items.get(position);
        holder.tvStatus.setText(e.connected ? "وصل شد" : "قطع شد");
        holder.tvTime.setText(sdf.format(new Date(e.timestamp)));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvStatus, tvTime;
        VH(@NonNull View itemView) {
            super(itemView);
            tvStatus = itemView.findViewById(R.id.tvEventStatus);
            tvTime = itemView.findViewById(R.id.tvEventTime);
        }
    }
}
