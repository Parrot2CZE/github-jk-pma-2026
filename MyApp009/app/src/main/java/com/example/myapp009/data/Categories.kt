package com.example.myapp009.data

import android.content.Context
import com.example.myapp009.R

/**
 * Kategorie poznámek.
 * Do DB se ukládá klíč (nezávislý na jazyce), uživateli se ukazuje
 * přeložený text ze strings.xml – díky tomu filtr funguje v češtině i angličtině.
 */
object Categories {
    const val GENERAL = "general"
    const val SCHOOL = "school"
    const val WORK = "work"
    const val PERSONAL = "personal"

    val keys = listOf(GENERAL, SCHOOL, WORK, PERSONAL)

    fun label(context: Context, key: String): String = when (key) {
        GENERAL -> context.getString(R.string.category_general)
        SCHOOL -> context.getString(R.string.category_school)
        WORK -> context.getString(R.string.category_work)
        PERSONAL -> context.getString(R.string.category_personal)
        else -> key
    }

    fun labels(context: Context): List<String> = keys.map { label(context, it) }
}
