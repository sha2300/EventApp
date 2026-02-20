package com.example.eventapp.repo;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.eventapp.dao.EventDao;
import com.example.eventapp.database.AppDatabase;
import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.entity.EventGuestCrossRef;
import com.example.eventapp.model.EventFull;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventRepository {

    private final EventDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public EventRepository(Application app) {
        dao = AppDatabase.get(app).eventDao();
    }

    public LiveData<List<EventFull>> allEvents() { return dao.getAllEvents(); }
    public LiveData<EventFull> full(long eventId) { return dao.getEventFull(eventId); }

    public void insert(EventEntity e, CallbackLong cb) {
        io.execute(() -> {
            long id = dao.insert(e);
            if (cb != null) cb.onDone(id);
        });
    }

    public void update(EventEntity e) { io.execute(() -> dao.update(e)); }
    public void delete(EventEntity e) { io.execute(() -> dao.delete(e)); }

    public void addGuest(long eventId, long personId) {
        io.execute(() -> dao.addGuest(new EventGuestCrossRef(eventId, personId)));
    }

    public void removeGuest(long eventId, long personId) {
        io.execute(() -> dao.removeGuest(eventId, personId));
    }

    public interface CallbackLong { void onDone(long id); }
}