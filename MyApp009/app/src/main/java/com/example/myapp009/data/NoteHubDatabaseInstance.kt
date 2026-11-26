package com.example.myapp009.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Objekt, který zajišťuje, že v aplikaci bude existovat
 * pouze jedna instance databáze (tzv. Singleton).
 */
object NoteHubDatabaseInstance {

    /* @Volatile – změna hodnoty v jednom vlákně je okamžitě vidět ve všech ostatních. */
    @Volatile
    private var INSTANCE: NoteHubDatabase? = null

    /**
     * MIGRACE z verze 1 na 2:
     * přidáme sloupce createdAt (Long) a category (String).
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE note_table ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE note_table ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")
        }
    }

    /**
     * MIGRACE z verze 2 na 3:
     * - přidáme sloupec tag (String, výchozí prázdný)
     * - české názvy kategorií převedeme na jazykově neutrální klíče
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE note_table ADD COLUMN tag TEXT NOT NULL DEFAULT ''")

            db.execSQL("UPDATE note_table SET category = 'general' WHERE category = 'General'")
            db.execSQL("UPDATE note_table SET category = 'school' WHERE category = 'Škola'")
            db.execSQL("UPDATE note_table SET category = 'work' WHERE category = 'Práce'")
            db.execSQL("UPDATE note_table SET category = 'personal' WHERE category = 'Osobní'")
        }
    }

    /**
     * Vrátí instanci databáze. Pokud ještě neexistuje, vytvoří ji.
     */
    fun getDatabase(context: Context): NoteHubDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                NoteHubDatabase::class.java,
                "notehub_database"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
            INSTANCE = instance
            instance
        }
    }
}
