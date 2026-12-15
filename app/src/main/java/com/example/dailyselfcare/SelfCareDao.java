package com.example.dailyselfcare;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SelfCareDao {

    @Query("SELECT * FROM self_care_entries ORDER BY timestamp DESC")
    List<SelfCareEntry> getAllEntries();

    @Query("SELECT * FROM self_care_entries WHERE id = :entryId LIMIT 1")
    SelfCareEntry getEntryById(int entryId);

    @Insert
    long insertEntry(SelfCareEntry entry);

    @Update
    void updateEntry(SelfCareEntry entry);

    @Delete
    void deleteEntry(SelfCareEntry entry);
}