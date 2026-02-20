package com.example.eventapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.entity.PersonEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PersonAdapter extends RecyclerView.Adapter<PersonAdapter.VH> {

    public interface Listener {
        void onAction(PersonEntity p);
        void onClick(PersonEntity p);
    }

    private final Listener listener;
    private final List<PersonEntity> items = new ArrayList<>();

    // режим для guests: если setModeGuests(true), показываем add/remove
    private boolean modeGuests = false;
    private final Set<Long> currentGuests = new HashSet<>();

    public PersonAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setModeGuests(boolean modeGuests) {
        this.modeGuests = modeGuests;
        notifyDataSetChanged();
    }

    public void setCurrentGuests(List<PersonEntity> guests) {
        currentGuests.clear();
        if (guests != null) {
            for (PersonEntity p : guests) currentGuests.add(p.id);
        }
        notifyDataSetChanged();
    }

    public void submit(List<PersonEntity> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_person, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        PersonEntity p = items.get(position);

        h.tvName.setText(p.name == null ? "" : p.name);
        h.tvContacts.setText(p.contacts == null ? "" : p.contacts);

        if (modeGuests) {
            boolean isGuest = currentGuests.contains(p.id);
            h.btnAction.setText(isGuest ? "Удалить из гостей" : "Добавить гостем");
            h.btnAction.setOnClickListener(v -> listener.onAction(p));
        } else {
            h.btnAction.setText("Открыть");
            h.btnAction.setOnClickListener(v -> listener.onClick(p));
        }

        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvContacts;
        Button btnAction;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvContacts = itemView.findViewById(R.id.tvContacts);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}