package com.example.eventapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventapp.R;
import com.example.eventapp.model.EventFull;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.MainActivity;
import com.example.eventapp.viewmodels.EventsViewModel;
import com.example.eventapp.util.DateTime;
import com.example.eventapp.util.InviteUtils;
import com.example.eventapp.util.Prefs;

import java.util.StringJoiner;

public class EventDetailsFragment extends Fragment {

    private static final String ARG_ID = "event_id";

    public static EventDetailsFragment newInstance(long eventId) {
        EventDetailsFragment f = new EventDetailsFragment();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, eventId);
        f.setArguments(b);
        return f;
    }

    private EventsViewModel vm;
    private long eventId;

    public EventDetailsFragment() {
        super(R.layout.fragment_event_details);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(EventsViewModel.class);
        eventId = getArguments() == null ? -1 : getArguments().getLong(ARG_ID, -1);

        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextView tvRole = view.findViewById(R.id.tvRole);
        TextView tvOrganizer = view.findViewById(R.id.tvOrganizer);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvAddress = view.findViewById(R.id.tvAddress);
        TextView tvGuests = view.findViewById(R.id.tvGuests);

        Button btnManageGuests = view.findViewById(R.id.btnManageGuests);
        Button btnInvite = view.findViewById(R.id.btnInvite);
        Button btnEdit = view.findViewById(R.id.btnEdit);
        Button btnDelete = view.findViewById(R.id.btnDelete);

        long me = Prefs.getCurrentUserId(requireContext());

        vm.full(eventId).observe(getViewLifecycleOwner(), full -> {
            if (full == null || full.event == null) return;

            tvTitle.setText(nvl(full.event.title));
            tvDate.setText("Дата: " + DateTime.format(full.event.dateTimeMillis));
            tvAddress.setText("Адрес: " + nvl(full.event.address));

            String orgName = full.organizer == null ? "-" : nvl(full.organizer.name);
            tvOrganizer.setText("Организатор: " + orgName);

            boolean isOrganizer = full.event.organizerId == me;
            boolean isInvited = containsGuest(full, me);
            tvRole.setText("Роль: " + (isOrganizer ? "Я организатор" : (isInvited ? "Я приглашён" : "Другое")));

            StringJoiner sj = new StringJoiner(", ");
            if (full.guests != null) {
                for (PersonEntity p : full.guests) sj.add(nvl(p.name));
            }
            tvGuests.setText("Гости: " + (sj.length() == 0 ? "-" : sj.toString()));

            btnManageGuests.setOnClickListener(v ->
                    ((MainActivity) requireActivity()).open(GuestsManageFragment.newInstance(eventId), true)
            );

            btnEdit.setOnClickListener(v ->
                    ((MainActivity) requireActivity()).open(EventEditFragment.newEdit(eventId), true)
            );

            btnDelete.setOnClickListener(v -> {
                vm.delete(full.event);
                Toast.makeText(requireContext(), "Удалено", Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().popBackStack();
            });

            btnInvite.setOnClickListener(v -> sendInvites(full));
        });
    }

    private void sendInvites(EventFull full) {
        if (full.guests == null || full.guests.isEmpty()) {
            Toast.makeText(requireContext(), "Список гостей пуст", Toast.LENGTH_SHORT).show();
            return;
        }
        int sent = 0;
        for (PersonEntity p : full.guests) {
            if (InviteUtils.looksLikeEmail(p.contacts)) {
                String subject = "Приглашение: " + nvl(full.event.title);
                String body = "Приглашаю на мероприятие!\n\n" +
                        "Название: " + nvl(full.event.title) + "\n" +
                        "Дата: " + DateTime.format(full.event.dateTimeMillis) + "\n" +
                        "Адрес: " + nvl(full.event.address) + "\n";
                InviteUtils.sendEmailInvite(requireContext(), p.contacts.trim(), subject, body);
                sent++;
            }
        }
        if (sent == 0) {
            Toast.makeText(requireContext(), "Нет email в contacts у гостей", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean containsGuest(EventFull e, long personId) {
        if (e.guests == null) return false;
        for (var g : e.guests) if (g.id == personId) return true;
        return false;
    }

    private String nvl(String s) { return s == null ? "" : s; }
}
