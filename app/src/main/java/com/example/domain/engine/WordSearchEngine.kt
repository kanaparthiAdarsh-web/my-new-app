package com.example.domain.engine

import com.example.domain.generator.GridGenerator
import com.example.domain.model.GridCell
import com.example.domain.model.GridPosition
import com.example.domain.model.LevelConfig
import com.example.domain.model.WordItem
import com.example.domain.model.WordPlacement
import kotlin.math.abs

/**
 * Core game engine component for generating word search grids and managing word selection state.
 * This class encapsulates state calculations, making it easily testable and reusable.
 */
class WordSearchEngine {

    sealed interface SelectionResult {
        data class WordFound(
            val word: String,
            val pointsGained: Int,
            val updatedGrid: List<List<GridCell>>,
            val updatedWordBank: List<WordItem>,
            val allFound: Boolean
        ) : SelectionResult

        object InvalidSelection : SelectionResult
        object AlreadyFound : SelectionResult
    }

    /**
     * Generates a new puzzle grid and placements using LevelConfig.
     */
    fun generatePuzzle(config: LevelConfig, customWords: List<String>? = null): GridGenerator.GenerationResult {
        return GridGenerator.generateGrid(config, customWords)
    }

    /**
     * Calculates the sequence of cells forming a straight line (orthogonal or diagonal)
     * between a start cell and an end/hovered cell.
     */
    fun calculateStraightLine(
        start: GridCell,
        end: GridCell,
        grid: List<List<GridCell>>
    ): List<GridCell> {
        val startRow = start.position.row
        val startCol = start.position.col
        val endRow = end.position.row
        val endCol = end.position.col

        val dRow = endRow - startRow
        val dCol = endCol - startCol

        // Only allow orthogonal (horizontal/vertical) or perfect diagonal (abs dRow == abs dCol)
        val isValidLine = dRow == 0 || dCol == 0 || abs(dRow) == abs(dCol)
        if (!isValidLine) return emptyList()

        // Calculate direction steps
        val stepRow = if (dRow == 0) 0 else dRow / abs(dRow)
        val stepCol = if (dCol == 0) 0 else dCol / abs(dCol)

        val cells = mutableListOf<GridCell>()
        var currentRow = startRow
        var currentCol = startCol
        val targetSize = if (dRow != 0) abs(dRow) else abs(dCol)

        for (i in 0..targetSize) {
            if (currentRow in grid.indices && currentCol in grid[currentRow].indices) {
                cells.add(grid[currentRow][currentCol])
            }
            currentRow += stepRow
            currentCol += stepCol
        }
        return cells
    }

    /**
     * Validates if the currently selected cells form a valid word (forward or backward) in the puzzle placements.
     * If valid, updates the grid and word bank found states, assigns unique color highlighting, and returns points.
     */
    fun validateSelection(
        selectedCells: List<GridCell>,
        placements: List<WordPlacement>,
        wordBank: List<WordItem>,
        grid: List<List<GridCell>>,
        levelConfig: LevelConfig
    ): SelectionResult {
        if (selectedCells.isEmpty()) return SelectionResult.InvalidSelection

        // Join selected characters to form the word string
        val selectedText = selectedCells.map { it.char }.joinToString("")
        val reversedText = selectedText.reversed()

        // Match against eligible word placements that have not been found yet
        val matchPlacement = placements.find { placement ->
            val matchForward = placement.word == selectedText
            val matchBackward = placement.word == reversedText
            matchForward || matchBackward
        } ?: return SelectionResult.InvalidSelection

        val word = matchPlacement.word
        val alreadyFound = wordBank.any { it.word == word && it.isFound }
        if (alreadyFound) {
            return SelectionResult.AlreadyFound
        }

        // Calculate a color ID (1-5 loop) based on the number of currently found words
        val foundWordsCount = wordBank.count { it.isFound }
        val assignedColorId = (foundWordsCount % 5) + 1

        // Permanently update characters in grid
        val updatedGrid = grid.map { rowList ->
            rowList.map { cell ->
                val isInPlacement = matchPlacement.positions.any { pos ->
                    pos.row == cell.position.row && pos.col == cell.position.col
                }
                if (isInPlacement) {
                    cell.copy(isFound = true, highlightColor = assignedColorId)
                } else {
                    cell
                }
            }
        }

        // Update the word bank
        val updatedWordBank = wordBank.map { wordItem ->
            if (wordItem.word == word) {
                wordItem.copy(isFound = true, highlightColor = assignedColorId)
            } else {
                wordItem
            }
        }

        val allFound = updatedWordBank.all { it.isFound }
        val pointsGained = levelConfig.pointsPerWord

        return SelectionResult.WordFound(
            word = word,
            pointsGained = pointsGained,
            updatedGrid = updatedGrid,
            updatedWordBank = updatedWordBank,
            allFound = allFound
        )
    }

    /**
     * Helper to check if a word is already marked as found in the word bank.
     */
    fun isWordAlreadyFound(wordBank: List<WordItem>, word: String): Boolean {
        return wordBank.any { it.word == word && it.isFound }
    }
}
