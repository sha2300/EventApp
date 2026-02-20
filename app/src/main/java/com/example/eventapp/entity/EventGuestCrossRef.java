package com.example.eventapp.entity;

import androidx.room.Entity;

@Entity(
        tableName = "event_guest",
        primaryKeys = {"eventId", "personId"}
)
public class EventGuestCrossRef {
    public long eventId;
    public long personId;

    public EventGuestCrossRef(long eventId, long personId) {
        this.eventId = eventId;
        this.personId = personId;
    }
}