package com.example.netregister.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ConnectionEventDao {

    @Insert
    long insert(ConnectionEventEntity event);

    @Query("SELECT * FROM connection_events ORDER BY timestamp DESC LIMIT 1")
    ConnectionEventEntity getLatest();

    @Query("SELECT * FROM connection_events ORDER BY timestamp DESC LIMIT :limit")
    List<ConnectionEventEntity> getLatestList(int limit);

    @Query("DELETE FROM connection_events")
    void clearAll();
}
