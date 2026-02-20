package com.example.eventapp.repo;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.eventapp.dao.PersonDao;
import com.example.eventapp.database.AppDatabase;
import com.example.eventapp.entity.PersonEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PersonRepository {

    private final PersonDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public PersonRepository(Application app) {
        dao = AppDatabase.get(app).personDao();
    }

    public LiveData<List<PersonEntity>> all() { return dao.getAll(); }
    public LiveData<List<PersonEntity>> search(String q) { return dao.searchByName(q); }
    public LiveData<PersonEntity> byId(long id) { return dao.getById(id); }

    public void insert(PersonEntity p, CallbackLong cb) {
        io.execute(() -> {
            long id = dao.insert(p);
            if (cb != null) cb.onDone(id);
        });
    }

    public void update(PersonEntity p) { io.execute(() -> dao.update(p)); }
    public void delete(PersonEntity p) { io.execute(() -> dao.delete(p)); }

    // Для Spinner (организатор/фильтр) — достаём синхронно в фоне
    public void getAllSync(CallbackList cb) {
        io.execute(() -> {
            List<PersonEntity> list = dao.getAllSync();
            if (cb != null) cb.onDone(list);
        });
    }

    public interface CallbackLong { void onDone(long id); }
    public interface CallbackList { void onDone(List<PersonEntity> list); }
}