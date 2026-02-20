package com.example.eventapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.eventapp.dao.EventDao;
import com.example.eventapp.dao.PersonDao;
import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.entity.EventGuestCrossRef;
import com.example.eventapp.entity.PersonEntity;

@Database(
        entities = {PersonEntity.class, EventEntity.class, EventGuestCrossRef.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract PersonDao personDao();
    public abstract EventDao eventDao();

    public static AppDatabase get(Context ctx) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    ctx.getApplicationContext(),
                                    AppDatabase.class,
                                    "party_planner.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}