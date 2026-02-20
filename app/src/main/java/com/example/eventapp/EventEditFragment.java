package com.example.eventapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventapp.R;
import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.viewmodels.EventsViewModel;
import com.example.eventapp.viewmodels.PersonsViewModel;
import com.example.eventapp.util.DateTime;
import com.example.eventapp.util.Prefs;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class EventEditFragment extends Fragment {

    private static final String ARG_EVENT_ID = "event_id";
    private static final String ARG_MODE = "mode";
    private static final int MODE_CREATE = 1;
    private static final int MODE_EDIT = 2;

    public static EventEditFragment newCreate() {
        EventEditFragment f = new EventEditFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_MODE, MODE_CREATE);
        f.setArguments(b);
        return f;
    }

    public static EventEditFragment newEdit(long eventId) {
        EventEditFragment f = new EventEditFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_MODE, MODE_EDIT);
        b.putLong(ARG_EVENT_ID, eventId);
        f.setArguments(b);
        return f;
    }

    private EventsViewModel eventsVm;
    private PersonsViewModel personsVm;

    private final List<PersonEntity> persons = new ArrayList<>();
    private long pickedMillis = -1;

    public EventEditFragment() {
        super(R.layout.fragment_event_edit);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        eventsVm = new ViewModelProvider(this).get(EventsViewModel.class);
        personsVm = new ViewModelProvider(this).get(PersonsViewModel.class);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAddress = view.findViewById(R.id.etAddress);
        EditText etPosterUrl = view.findViewById(R.id.etPosterUrl);
        Spinner spOrganizer = view.findViewById(R.id.spOrganizer);
        TextView tvPickedDate = view.findViewById(R.id.tvPickedDate);
        Button btnPickDate = view.findViewById(R.id.btnPickDate);
        Button btnSave = view.findViewById(R.id.btnSave);

        int mode = getArguments() == null ? MODE_CREATE : getArguments().getInt(ARG_MODE, MODE_CREATE);
        long eventId = getArguments() == null ? -1 : getArguments().getLong(ARG_EVENT_ID, -1);

        // загрузим persons для Spinner
        personsVm.getAllSync(list -> requireActivity().runOnUiThread(() -> {
            persons.clear();
            if (list != null) persons.addAll(list);

            List<String> names = new ArrayList<>();
            for (PersonEntity p : persons) names.add(p.name == null ? ("Person #" + p.id) : p.name);

            ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
            ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spOrganizer.setAdapter(ad);

            // default organizer = me
            long me = Prefs.getCurrentUserId(requireContext());
            int idx = 0;
            for (int i = 0; i < persons.size(); i++) {
                if (persons.get(i).id == me) { idx = i; break; }
            }
            spOrganizer.setSelection(idx);
        }));

        btnPickDate.setOnClickListener(v -> pickDateTime(tvPickedDate));

        if (mode == MODE_EDIT && eventId > 0) {
            eventsVm.full(eventId).observe(getViewLifecycleOwner(), full -> {
                if (full == null || full.event == null) return;
                etTitle.setText(full.event.title);
                etAddress.setText(full.event.address);
                etPosterUrl.setText(full.event.posterUrl);

                pickedMillis = full.event.dateTimeMillis;
                tvPickedDate.setText("Дата: " + DateTime.format(pickedMillis));

                // выбрать organizer в spinner (когда persons уже загрузятся — может быть позже)
                view.postDelayed(() -> {
                    for (int i = 0; i < persons.size(); i++) {
                        if (persons.get(i).id == full.event.organizerId) {
                            spOrganizer.setSelection(i);
                            break;
                        }
                    }
                }, 200);
            });
        }

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String poster = etPosterUrl.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pickedMillis <= 0) {
                Toast.makeText(requireContext(), "Выберите дату и время", Toast.LENGTH_SHORT).show();
                return;
            }
            if (persons.isEmpty()) {
                Toast.makeText(requireContext(), "Сначала добавьте людей (Person)", Toast.LENGTH_SHORT).show();
                return;
            }

            int pos = spOrganizer.getSelectedItemPosition();
            long organizerId = persons.get(Math.max(0, pos)).id;

            EventEntity e = new EventEntity();
            e.title = title;
            e.address = address;
            e.posterUrl = poster;
            e.dateTimeMillis = pickedMillis;
            e.organizerId = organizerId;

            if (mode == MODE_CREATE) {
                eventsVm.insert(e, id -> requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Создано", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                }));
            } else {
                e.id = eventId;
                eventsVm.update(e);
                Toast.makeText(requireContext(), "Сохранено", Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }

    private void pickDateTime(TextView tv) {
        Calendar cal = Calendar.getInstance();

        DatePickerDialog dp = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(Calendar.YEAR, year);
                    picked.set(Calendar.MONTH, month);
                    picked.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    TimePickerDialog tp = new TimePickerDialog(requireContext(),
                            (view1, hourOfDay, minute) -> {
                                picked.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                picked.set(Calendar.MINUTE, minute);
                                picked.set(Calendar.SECOND, 0);
                                picked.set(Calendar.MILLISECOND, 0);

                                pickedMillis = picked.getTimeInMillis();
                                tv.setText("Дата: " + DateTime.format(pickedMillis));
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true);

                    tp.show();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        dp.show();
    }
}
