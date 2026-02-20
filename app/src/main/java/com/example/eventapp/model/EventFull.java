package com.example.eventapp.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import com.example.eventapp.entity.EventEntity;
import com.example.eventapp.entity.EventGuestCrossRef;
import com.example.eventapp.entity.PersonEntity;

import java.util.List;

public class EventFull {

    @Embedded
    public EventEntity event;

    @Relation(parentColumn = "organizerId", entityColumn = "id")
    public PersonEntity organizer;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = EventGuestCrossRef.class,
                    parentColumn = "eventId",
                    entityColumn = "personId"
            )
    )
    public List<PersonEntity> guests;
}