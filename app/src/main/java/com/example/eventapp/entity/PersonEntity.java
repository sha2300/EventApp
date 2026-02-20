package com.example.eventapp.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "persons")
public class PersonEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public String photoUrl;
    public String contacts;
}