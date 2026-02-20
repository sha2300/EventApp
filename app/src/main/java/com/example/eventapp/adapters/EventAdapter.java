package com.example.eventapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.model.EventFull;
import com.example.eventapp.util.DateTime;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.VH> {

    public interface Listener {
        void onClick(EventFull e);
    }

    private final Listener listener;
    private final long currentUserId;
    private final List<EventFull> items = new ArrayList<>();

    public EventAdapter(long currentUserId, Listener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void submit(List<EventFull> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        EventFull e = items.get(position);

        boolean isOrganizer = (e.event.organizerId == currentUserId);
        h.tvRole.setText(isOrganizer ? "Я организатор" : "Я приглашён");

        h.tvTitle.setText(nvl(e.event.title));
        h.tvDate.setText(DateTime.format(e.event.dateTimeMillis));

        String orgName = (e.organizer == null) ? "-" : nvl(e.organizer.name);
        h.tvOrganizer.setText("Организатор: " + orgName);

        h.tvAddress.setText(nvl(e.event.address));

        int guests = (e.guests == null) ? 0 : e.guests.size();
        h.tvGuestsCount.setText("Гостей: " + guests);

        h.itemView.setOnClickListener(v -> listener.onClick(e));
    }

    private String nvl(String s) { return (s == null) ? "" : s; }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvRole, tvTitle, tvDate, tvOrganizer, tvAddress, tvGuestsCount;
        VH(@NonNull View itemView) {
            super(itemView);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvOrganizer = itemView.findViewById(R.id.tvOrganizer);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvGuestsCount = itemView.findViewById(R.id.tvGuestsCount);
        }
    }
}