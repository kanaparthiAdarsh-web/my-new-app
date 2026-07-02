package com.example.domain.model

data class GridPosition(
    val row: Int,
    val col: Int
) {
    fun step(dRow: Int, dCol: Int, steps: Int = 1): GridPosition {
        return GridPosition(row + dRow * steps, col + dCol * steps)
    }
}
