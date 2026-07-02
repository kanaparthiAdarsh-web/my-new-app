package com.example.domain.model

data class WordItem(
    val word: String,
    val isFound: Boolean = false,
    val highlightColor: Int = 0
)
