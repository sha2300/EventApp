package com.example.eventapp;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventapp.R;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.MainActivity;
import com.example.eventapp.adapters.PersonAdapter;
import com.example.eventapp.viewmodels.PersonsViewModel;
import com.example.eventapp.util.Prefs;

public class PersonsListFragment extends Fragment {

    private PersonsViewModel vm;
    private PersonAdapter adapter;
    private long selectedMeId = -1;

    public PersonsListFragment() {
        super(R.layout.fragment_persons_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(PersonsViewModel.class);

        Button btnAdd = view.findViewById(R.id.btnAddPerson);
        Button btnSetMe = view.findViewById(R.id.btnSetMe);

        RecyclerView rv = view.findViewById(R.id.rvPersons);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new PersonAdapter(new PersonAdapter.Listener() {
            @Override public void onAction(PersonEntity p) {
                // не используется в этом экране
            }

            @Override public void onClick(PersonEntity p) {
                selectedMeId = p.id;
                ((MainActivity) requireActivity()).open(PersonEditFragment.newEdit(p.id), true);
            }
        });
        adapter.setModeGuests(false);
        rv.setAdapter(adapter);

        vm.all().observe(getViewLifecycleOwner(), adapter::submit);

        btnAdd.setOnClickListener(v ->
                ((MainActivity) requireActivity()).open(PersonEditFragment.newCreate(), true)
        );

        btnSetMe.setOnClickListener(v -> {
            if (selectedMeId <= 0) {
                Toast.makeText(requireContext(), "Открой Person (тап по карточке), чтобы выбрать 'меня'", Toast.LENGTH_SHORT).show();
                return;
            }
            Prefs.setCurrentUserId(requireContext(), selectedMeId);
            Toast.makeText(requireContext(), "Текущий пользователь установлен", Toast.LENGTH_SHORT).show();
        });
    }
}
