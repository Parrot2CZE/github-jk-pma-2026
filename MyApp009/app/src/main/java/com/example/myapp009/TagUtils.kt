package com.example.myapp009

/**
 * Úprava štítku před uložením: ořízne mezery a případný # na začátku,
 * aby „#Android“, „ android“ i „android“ byly stejný štítek.
 */
fun normalizeTag(input: String): String =
    input.trim().removePrefix("#").trim().lowercase()
