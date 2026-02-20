package com.example.eventapp;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import com.example.eventapp.adapters.EventAdapter;
import com.example.eventapp.model.EventFull;
import com.example.eventapp.util.Prefs;
import com.example.eventapp.viewmodels.EventsViewModel;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventsListFragment extends Fragment {

    private EventsViewModel vm;
    private EventAdapter adapter;

    // UI state:
    private int currentTab = 0; // 0=my, 1=invited, 2=all
    private FilterSortState state = new FilterSortState();

    public EventsListFragment() {
        super(R.layout.fragment_events_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        long me = Prefs.getCurrentUserId(requireContext());

        vm = new ViewModelProvider(this).get(EventsViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvEvents);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EventAdapter(me, e ->
                ((MainActivity) requireActivity()).open(EventDetailsFragment.newInstance(e.event.id), true)
        );
        rv.setAdapter(adapter);

        TabLayout tabs = view.findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText("Мои"));
        tabs.addTab(tabs.newTab().setText("Приглашённые"));
        tabs.addTab(tabs.newTab().setText("Все"));

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                // данные обновятся через наблюдателя vm.allEvents()
                // применим фильтры/сортировку в applyState()
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        view.findViewById(R.id.btnAddEvent).setOnClickListener(v ->
                ((MainActivity) requireActivity()).open(EventEditFragment.newCreate(), true)
        );

        view.findViewById(R.id.btnFilterSort).setOnClickListener(v ->
                ((MainActivity) requireActivity()).open(FilterSortFragment.newInstance(state), true)
        );

        // получаем результат фильтра/сортировки
        getParentFragmentManager().setFragmentResultListener(
                FilterSortFragment.REQ_KEY,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> {
                    state = FilterSortState.fromBundle(bundle);
                    // применяем поверх текущего списка
                    // (наблюдатель ниже обновит dataCache и вызовет applyState())
                    // тут просто форсим перерисовку на последнем кеше:
                    if (dataCache != null) applyState(dataCache, me);
                }
        );

        // меню "Люди"
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu_events_list, menu);
            }
            @Override public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_persons) {
                    ((MainActivity) requireActivity()).open(new PersonsListFragment(), true);
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner());

        vm.allEvents().observe(getViewLifecycleOwner(), list -> {
            dataCache = list;
            applyState(list, me);
        });
    }

    private List<EventFull> dataCache;

    private void applyState(List<EventFull> all, long me) {
        List<EventFull> base = new ArrayList<>();
        long now = System.currentTimeMillis();

        for (EventFull e : all) {
            boolean isOrganizer = (e.event.organizerId == me);
            boolean isInvited = containsGuest(e, me);

            // вкладка:
            if (currentTab == 0 && !isOrganizer) continue;
            if (currentTab == 1 && !isInvited) continue;
            // currentTab==2 -> все

            // фильтр:
            if (state.filterType == FilterSortState.FILTER_FUTURE && e.event.dateTimeMillis < now) continue;
            if (state.filterType == FilterSortState.FILTER_PAST && e.event.dateTimeMillis >= now) continue;
            if (state.filterType == FilterSortState.FILTER_BY_ORGANIZER && state.personId > 0) {
                if (e.event.organizerId != state.personId) continue;
            }
            if (state.filterType == FilterSortState.FILTER_BY_GUEST && state.personId > 0) {
                if (!containsGuest(e, state.personId)) continue;
            }

            base.add(e);
        }

        // сортировка:
        if (state.sortType == FilterSortState.SORT_DATE) {
            base.sort(Comparator.comparingLong(o -> o.event.dateTimeMillis));
        } else if (state.sortType == FilterSortState.SORT_ORGANIZER) {
            base.sort((a, b) -> {
                String an = (a.organizer == null || a.organizer.name == null) ? "" : a.organizer.name;
                String bn = (b.organizer == null || b.organizer.name == null) ? "" : b.organizer.name;
                return an.compareToIgnoreCase(bn);
            });
        } else if (state.sortType == FilterSortState.SORT_GUESTS) {
            base.sort((a, b) -> Integer.compare(
                    (b.guests == null ? 0 : b.guests.size()),
                    (a.guests == null ? 0 : a.guests.size())
            ));
        }

        adapter.submit(base);
    }

    private boolean containsGuest(EventFull e, long personId) {
        if (e.guests == null) return false;
        for (var g : e.guests) if (g.id == personId) return true;
        return false;
    }
}
