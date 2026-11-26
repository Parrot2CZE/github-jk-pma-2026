package com.example.myapp009.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entita = jeden řádek tabulky note_table.
 */
@Entity(tableName = "note_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,  // ID poznámky, automaticky generované
    val title: String,    // Název poznámky
    val content: String,  // Obsah (popis) poznámky

    // nový atribut 1 — timestamp (009h)
    val createdAt: Long = System.currentTimeMillis(),

    // nový atribut 2 — kategorie (009h)
    // Ukládáme jazykově neutrální klíč (general / school / work / personal),
    // text se zobrazí podle jazyka telefonu – viz Categories.kt
    val category: String = Categories.GENERAL,

    // nový atribut 3 — štítek / tag (verze 3), prázdný = bez štítku
    val tag: String = ""
)
