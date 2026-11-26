package com.example.myapp009.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO = rozhraní s operacemi nad tabulkou note_table (CRUD).
 */
@Dao
interface NoteDao {

    // C – Create
    @Insert
    suspend fun insert(note: Note)

    // R – Read: všechny poznámky, nejnovější nahoře. Flow = seznam se sám aktualizuje při změně v DB.
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // R – Read: jedna poznámka podle ID (pro editaci)
    @Query("SELECT * FROM note_table WHERE id = :id")
    suspend fun getNoteById(id: Int): Note?

    // R – Read: fulltextové hledání v názvu i obsahu (009i)
    @Query(
        "SELECT * FROM note_table " +
        "WHERE title LIKE '%' || :search || '%' OR content LIKE '%' || :search || '%' " +
        "ORDER BY id DESC"
    )
    fun searchNotes(search: String): Flow<List<Note>>

    // R – Read: kombinovaný filtr – hledaný text + kategorie + štítek.
    // Prázdný parametr ('') znamená „nefiltrovat podle toho“.
    @Query(
        "SELECT * FROM note_table " +
        "WHERE (:category = '' OR category = :category) " +
        "AND (:tag = '' OR tag = :tag) " +
        "AND (:search = '' OR title LIKE '%' || :search || '%' OR content LIKE '%' || :search || '%') " +
        "ORDER BY id DESC"
    )
    fun filterNotes(search: String, category: String, tag: String): Flow<List<Note>>

    // Seznam všech použitých štítků (pro filtr na hlavní obrazovce)
    @Query("SELECT DISTINCT tag FROM note_table WHERE tag != '' ORDER BY tag")
    fun getAllTags(): Flow<List<String>>

    // U – Update
    @Update
    suspend fun update(note: Note)

    // D – Delete
    @Delete
    suspend fun delete(note: Note)
}
