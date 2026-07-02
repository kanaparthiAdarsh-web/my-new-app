package com.example.domain.model

data class WordPlacement(
    val word: String,
    val positions: List<GridPosition>,
    val dRow: Int,
    val dCol: Int
)
