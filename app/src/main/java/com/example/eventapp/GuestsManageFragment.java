package com.example.eventapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.model.EventFull;
import com.example.eventapp.adapters.PersonAdapter;
import com.example.eventapp.viewmodels.EventsViewModel;
import com.example.eventapp.viewmodels.PersonsViewModel;

import java.util.List;

public class GuestsManageFragment extends Fragment {

    private static final String ARG_EVENT_ID = "event_id";

    public static GuestsManageFragment newInstance(long eventId) {
        GuestsManageFragment f = new GuestsManageFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_EVENT_ID, eventId);
        f.setArguments(b);
        return f;
    }

    private PersonsViewModel personsVm;
    private EventsViewModel eventsVm;

    private PersonAdapter adapter;
    private long eventId;
    private EventFull currentEvent;

    public GuestsManageFragment() {
        super(R.layout.fragment_guests_manage);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        eventId = getArguments() == null ? -1 : getArguments().getLong(ARG_EVENT_ID, -1);

        personsVm = new ViewModelProvider(this).get(PersonsViewModel.class);
        eventsVm = new ViewModelProvider(this).get(EventsViewModel.class);

        EditText etSearch = view.findViewById(R.id.etSearch);
        RecyclerView rv = view.findViewById(R.id.rvPersons);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new PersonAdapter(new PersonAdapter.Listener() {
            @Override public void onAction(PersonEntity p) {
                if (currentEvent == null) return;

                boolean isGuest = false;
                if (currentEvent.guests != null) {
                    for (PersonEntity g : currentEvent.guests) {
                        if (g.id == p.id) { isGuest = true; break; }
                    }
                }

                if (isGuest) {
                    eventsVm.removeGuest(eventId, p.id);
                    Toast.makeText(requireContext(), "Удалено из гостей", Toast.LENGTH_SHORT).show();
                } else {
                    eventsVm.addGuest(eventId, p.id);
                    Toast.makeText(requireContext(), "Добавлено в гости", Toast.LENGTH_SHORT).show();
                }
            }

            @Override public void onClick(PersonEntity p) {
                // не обязательно здесь открывать person
            }
        });
        adapter.setModeGuests(true);
        rv.setAdapter(adapter);

        personsVm.all().observe(getViewLifecycleOwner(), adapter::submit);

        eventsVm.full(eventId).observe(getViewLifecycleOwner(), full -> {
            currentEvent = full;
            if (full != null) adapter.setCurrentGuests(full.guests);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String q = s.toString().trim();
                if (q.isEmpty()) {
                    personsVm.all().observe(getViewLifecycleOwner(), adapter::submit);
                } else {
                    personsVm.search(q).observe(getViewLifecycleOwner(), adapter::submit);
                }
            }
        });
    }
}
