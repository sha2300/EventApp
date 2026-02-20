package com.example.eventapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventapp.R;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.MainActivity;
import com.example.eventapp.EventsListFragment;
import com.example.eventapp.viewmodels.PersonsViewModel;
import com.example.eventapp.util.Prefs;

public class PersonEditFragment extends Fragment {

    private static final String ARG_MODE = "mode";
    private static final String ARG_ID = "id";
    private static final int MODE_CREATE = 1;
    private static final int MODE_EDIT = 2;
    private static final int MODE_CREATE_ME = 3;

    public static PersonEditFragment newCreate() {
        PersonEditFragment f = new PersonEditFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_MODE, MODE_CREATE);
        f.setArguments(b);
        return f;
    }

    public static PersonEditFragment newEdit(long id) {
        PersonEditFragment f = new PersonEditFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_MODE, MODE_EDIT);
        b.putLong(ARG_ID, id);
        f.setArguments(b);
        return f;
    }

    public static PersonEditFragment newCreateMe() {
        PersonEditFragment f = new PersonEditFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_MODE, MODE_CREATE_ME);
        f.setArguments(b);
        return f;
    }

    private PersonsViewModel vm;

    public PersonEditFragment() {
        super(R.layout.fragment_person_edit);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(PersonsViewModel.class);

        TextView tvHeader = view.findViewById(R.id.tvHeader);
        EditText etName = view.findViewById(R.id.etName);
        EditText etContacts = view.findViewById(R.id.etContacts);
        EditText etPhotoUrl = view.findViewById(R.id.etPhotoUrl);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnDelete = view.findViewById(R.id.btnDelete);

        int mode = getArguments() == null ? MODE_CREATE : getArguments().getInt(ARG_MODE, MODE_CREATE);
        long id = getArguments() == null ? -1 : getArguments().getLong(ARG_ID, -1);

        if (mode == MODE_CREATE_ME) {
            tvHeader.setText("Мой профиль (Person)");
            btnDelete.setVisibility(View.GONE);
        } else if (mode == MODE_CREATE) {
            tvHeader.setText("Создать Person");
            btnDelete.setVisibility(View.GONE);
        } else {
            tvHeader.setText("Редактировать Person");
            btnDelete.setVisibility(View.VISIBLE);
        }

        if (mode == MODE_EDIT && id > 0) {
            vm.byId(id).observe(getViewLifecycleOwner(), p -> {
                if (p == null) return;
                etName.setText(p.name);
                etContacts.setText(p.contacts);
                etPhotoUrl.setText(p.photoUrl);
            });
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String contacts = etContacts.getText().toString().trim();
            String photo = etPhotoUrl.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }

            PersonEntity p = new PersonEntity();
            p.name = name;
            p.contacts = contacts;
            p.photoUrl = photo;

            if (mode == MODE_EDIT) {
                p.id = id;
                vm.update(p);
                Toast.makeText(requireContext(), "Сохранено", Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().popBackStack();
            } else {
                vm.insert(p, newId -> requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Создано", Toast.LENGTH_SHORT).show();

                    if (mode == MODE_CREATE_ME) {
                        Prefs.setCurrentUserId(requireContext(), newId);
                        // идём на список мероприятий
                        ((MainActivity) requireActivity()).open(new EventsListFragment(), false);
                    } else {
                        requireActivity().getSupportFragmentManager().popBackStack();
                    }
                }));
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (mode != MODE_EDIT || id <= 0) return;
            PersonEntity p = new PersonEntity();
            p.id = id;
            vm.delete(p);
            Toast.makeText(requireContext(), "Удалено", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }
}
