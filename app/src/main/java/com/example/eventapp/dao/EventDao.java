package com.example.eventapp.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.entity.EventGuestCrossRef;
import com.example.eventapp.model.EventFull;

import java.util.List;

@Dao
public interface EventDao {

    @Insert
    long insert(EventEntity e);

    @Update
    void update(EventEntity e);

    @Delete
    void delete(EventEntity e);

    @Insert
    void addGuest(EventGuestCrossRef ref);

    @Query("DELETE FROM event_guest WHERE eventId = :eventId AND personId = :personId")
    void removeGuest(long eventId, long personId);

    @Transaction
    @Query("SELECT * FROM events ORDER BY dateTimeMillis ASC")
    LiveData<List<EventFull>> getAllEvents();

    @Transaction
    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    LiveData<EventFull> getEventFull(long eventId);
}