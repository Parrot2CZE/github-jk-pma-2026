package com.example.myapp009.data

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Databáze – propojuje entity a DAO.
 * version = 2 → přidány sloupce createdAt a category (viz MIGRATION_1_2).
 * version = 3 → přidán sloupec tag, kategorie převedeny na klíče (viz MIGRATION_2_3).
 */
@Database(
    entities = [Note::class],
    version = 3,
    exportSchema = false
)
abstract class NoteHubDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
