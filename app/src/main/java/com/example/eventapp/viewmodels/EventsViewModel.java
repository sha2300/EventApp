package com.example.eventapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.model.EventFull;
import com.example.eventapp.repo.EventRepository;

import java.util.List;

public class EventsViewModel extends AndroidViewModel {

    private final EventRepository repo;

    public EventsViewModel(@NonNull Application app) {
        super(app);
        repo = new EventRepository(app);
    }

    public LiveData<List<EventFull>> allEvents() { return repo.allEvents(); }
    public LiveData<EventFull> full(long eventId) { return repo.full(eventId); }

    public void insert(EventEntity e, EventRepository.CallbackLong cb) { repo.insert(e, cb); }
    public void update(EventEntity e) { repo.update(e); }
    public void delete(EventEntity e) { repo.delete(e); }

    public void addGuest(long eventId, long personId) { repo.addGuest(eventId, personId); }
    public void removeGuest(long eventId, long personId) { repo.removeGuest(eventId, personId); }
}