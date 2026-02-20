package com.example.eventapp.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class EventEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String posterUrl;
    public String address;

    public long dateTimeMillis;

    public long organizerId;
}