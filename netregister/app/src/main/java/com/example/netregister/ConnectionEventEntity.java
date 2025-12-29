package com.example.netregister.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "connection_events")
public class ConnectionEventEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public long timestamp;      // زمان به میلی‌ثانیه
    public boolean connected;   // وصل/قطع

    public ConnectionEventEntity(long timestamp, boolean connected) {
        this.timestamp = timestamp;
        this.connected = connected;
    }
}
