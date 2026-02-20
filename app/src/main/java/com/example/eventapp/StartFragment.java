package com.example.eventapp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.eventapp.util.Prefs;


public class StartFragment extends Fragment {

    public StartFragment() {
        super(R.layout.fragment_start);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button btnCreateMe = view.findViewById(R.id.btnCreateMe);
        Button btnContinue = view.findViewById(R.id.btnContinue);

        btnCreateMe.setOnClickListener(v -> {
            // Создаём "моего" Person
            ((MainActivity) requireActivity()).open(PersonEditFragment.newCreateMe(), true);
        });

        btnContinue.setOnClickListener(v -> {
            long me = Prefs.getCurrentUserId(requireContext());
            if (me <= 0) {
                Toast.makeText(requireContext(), "Сначала создай 'мой профиль' (Person)", Toast.LENGTH_SHORT).show();
                return;
            }
            ((MainActivity) requireActivity()).open(new EventsListFragment(), false);
        });
    }
}