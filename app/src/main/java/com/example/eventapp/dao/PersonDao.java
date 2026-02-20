package com.example.eventapp.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.eventapp.entity.PersonEntity;

import java.util.List;

@Dao
public interface PersonDao {

    @Insert
    long insert(PersonEntity p);

    @Update
    void update(PersonEntity p);

    @Delete
    void delete(PersonEntity p);

    @Query("SELECT * FROM persons ORDER BY name COLLATE NOCASE")
    LiveData<List<PersonEntity>> getAll();

    @Query("SELECT * FROM persons WHERE id = :id LIMIT 1")
    LiveData<PersonEntity> getById(long id);

    @Query("SELECT * FROM persons WHERE name LIKE '%' || :q || '%' ORDER BY name COLLATE NOCASE")
    LiveData<List<PersonEntity>> searchByName(String q);

    @Query("SELECT * FROM persons ORDER BY name COLLATE NOCASE")
    List<PersonEntity> getAllSync(); // для Spinner (простая синхронная)
}