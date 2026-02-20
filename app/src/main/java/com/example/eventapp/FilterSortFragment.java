package com.example.eventapp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.viewmodels.PersonsViewModel;

import java.util.ArrayList;
import java.util.List;

public class FilterSortFragment extends Fragment {

    public static final String REQ_KEY = "filter_sort_req";
    public static final String ARG_STATE = "arg_state";

    private PersonsViewModel personsVm;
    private final List<PersonEntity> persons = new ArrayList<>();

    public FilterSortFragment() {
        super(R.layout.fragment_filter_sort);
    }

    public static FilterSortFragment newInstance(FilterSortState state) {
        FilterSortFragment f = new FilterSortFragment();
        Bundle b = new Bundle();
        b.putBundle(ARG_STATE, state == null ? new FilterSortState().toBundle() : state.toBundle());
        f.setArguments(b);
        return f;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FilterSortState initial = FilterSortState.fromBundle(getArguments() == null ? null : getArguments().getBundle(ARG_STATE));

        RadioGroup rgFilter = view.findViewById(R.id.rgFilter);
        RadioGroup rgSort = view.findViewById(R.id.rgSort);
        Spinner spPerson = view.findViewById(R.id.spPerson);
        Button btnApply = view.findViewById(R.id.btnApply);

        personsVm = new ViewModelProvider(this).get(PersonsViewModel.class);

        // загрузим persons для Spinner
        personsVm.getAllSync(list -> {
            requireActivity().runOnUiThread(() -> {
                persons.clear();
                if (list != null) persons.addAll(list);

                List<String> names = new ArrayList<>();
                names.add("(не выбран)");
                for (PersonEntity p : persons) names.add(p.name == null ? ("Person #" + p.id) : p.name);

                ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, names);
                ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spPerson.setAdapter(ad);

                // поставить initial person
                if (initial.personId > 0) {
                    int idx = 0;
                    for (int i = 0; i < persons.size(); i++) {
                        if (persons.get(i).id == initial.personId) { idx = i + 1; break; }
                    }
                    spPerson.setSelection(idx);
                }
            });
        });

        // поставить initial radio
        setFilterRadio(rgFilter, initial.filterType);
        setSortRadio(rgSort, initial.sortType);

        btnApply.setOnClickListener(v -> {
            FilterSortState s = new FilterSortState();
            s.filterType = getFilterType(rgFilter);
            s.sortType = getSortType(rgSort);

            int pos = spPerson.getSelectedItemPosition();
            if (pos <= 0) {
                s.personId = -1;
            } else {
                s.personId = persons.get(pos - 1).id;
            }

            getParentFragmentManager().setFragmentResult(REQ_KEY, s.toBundle());
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private void setFilterRadio(RadioGroup rg, int filterType) {
        int id = R.id.rbFilterNone;
        if (filterType == FilterSortState.FILTER_FUTURE) id = R.id.rbFuture;
        else if (filterType == FilterSortState.FILTER_PAST) id = R.id.rbPast;
        else if (filterType == FilterSortState.FILTER_BY_ORGANIZER) id = R.id.rbOrganizer;
        else if (filterType == FilterSortState.FILTER_BY_GUEST) id = R.id.rbGuest;
        rg.check(id);
    }

    private void setSortRadio(RadioGroup rg, int sortType) {
        int id = R.id.rbSortDate;
        if (sortType == FilterSortState.SORT_ORGANIZER) id = R.id.rbSortOrganizer;
        else if (sortType == FilterSortState.SORT_GUESTS) id = R.id.rbSortGuests;
        rg.check(id);
    }

    private int getFilterType(RadioGroup rg) {
        int checked = rg.getCheckedRadioButtonId();
        if (checked == R.id.rbFuture) return FilterSortState.FILTER_FUTURE;
        if (checked == R.id.rbPast) return FilterSortState.FILTER_PAST;
        if (checked == R.id.rbOrganizer) return FilterSortState.FILTER_BY_ORGANIZER;
        if (checked == R.id.rbGuest) return FilterSortState.FILTER_BY_GUEST;
        return FilterSortState.FILTER_NONE;
    }

    private int getSortType(RadioGroup rg) {
        int checked = rg.getCheckedRadioButtonId();
        if (checked == R.id.rbSortOrganizer) return FilterSortState.SORT_ORGANIZER;
        if (checked == R.id.rbSortGuests) return FilterSortState.SORT_GUESTS;
        return FilterSortState.SORT_DATE;
    }
}
