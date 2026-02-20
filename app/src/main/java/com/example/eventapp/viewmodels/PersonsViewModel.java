package com.example.eventapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.eventapp.entity.PersonEntity;
import com.example.eventapp.repo.PersonRepository;

import java.util.List;

public class PersonsViewModel extends AndroidViewModel {

    private final PersonRepository repo;

    public PersonsViewModel(@NonNull Application app) {
        super(app);
        repo = new PersonRepository(app);
    }

    public LiveData<List<PersonEntity>> all() { return repo.all(); }
    public LiveData<List<PersonEntity>> search(String q) { return repo.search(q); }
    public LiveData<PersonEntity> byId(long id) { return repo.byId(id); }

    public void insert(PersonEntity p, PersonRepository.CallbackLong cb) { repo.insert(p, cb); }
    public void update(PersonEntity p) { repo.update(p); }
    public void delete(PersonEntity p) { repo.delete(p); }

    public void getAllSync(PersonRepository.CallbackList cb) { repo.getAllSync(cb); }
}