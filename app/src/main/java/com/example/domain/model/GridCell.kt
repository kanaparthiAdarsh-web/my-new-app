package com.example.domain.model

data class GridCell(
    val position: GridPosition,
    val char: Char,
    val isFound: Boolean = false,
    val isSelected: Boolean = false,
    val highlightColor: Int = 0 // Color ID/Index for visual flair when showing found words
)
