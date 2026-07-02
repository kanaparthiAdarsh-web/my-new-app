package com.example.domain.generator

import com.example.domain.model.GridCell
import com.example.domain.model.GridPosition
import com.example.domain.model.LevelConfig
import com.example.domain.model.WordPlacement
import java.util.Random

object GridGenerator {

    data class GenerationResult(
        val grid: List<List<GridCell>>,
        val placements: List<WordPlacement>
    )

    fun generateGrid(config: LevelConfig, customWords: List<String>? = null): GenerationResult {
        val random = Random(config.seed)
        val size = config.gridSize
        
        // 1. Initialize empty character grid (represented by spaces ' ')
        val charGrid = Array(size) { CharArray(size) { ' ' } }
        val placements = mutableListOf<WordPlacement>()

        // 2. Filter words that can physically fit
        val wordsSource = customWords ?: config.category.words
        val eligibleWords = wordsSource
            .map { it.uppercase().trim().replace(Regex("[^A-Z]"), "") }
            .filter { it.length <= size && it.isNotEmpty() }
            .shuffled(random)

        // 3. Define placement directions
        val directions = mutableListOf<Pair<Int, Int>>()
        // Horizontal forward
        directions.add(Pair(0, 1))
        // Vertical forward
        directions.add(Pair(1, 0))

        if (config.allowDiagonal) {
            directions.add(Pair(1, 1)) // Diagonal down-right
            directions.add(Pair(-1, 1)) // Diagonal up-right
        }

        if (config.allowReverse) {
            directions.add(Pair(0, -1)) // Horizontal reverse
            directions.add(Pair(-1, 0)) // Vertical reverse
            if (config.allowDiagonal) {
                directions.add(Pair(-1, -1)) // Diagonal up-left
                directions.add(Pair(1, -1)) // Diagonal down-left
            }
        }

        var wordsPlaced = 0
        val targetCount = config.targetWordsCount.coerceAtMost(eligibleWords.size)

        for (word in eligibleWords) {
            if (wordsPlaced >= targetCount) break

            var placed = false
            var attempts = 0
            val maxAttempts = 100

            while (!placed && attempts < maxAttempts) {
                attempts++
                val dir = directions[random.nextInt(directions.size)]
                val dRow = dir.first
                val dCol = dir.second

                // Select start range depending on direction vectors
                val startRow = when {
                    dRow > 0 -> random.nextInt(size - word.length + 1)
                    dRow < 0 -> random.nextInt(size - word.length + 1) + word.length - 1
                    else -> random.nextInt(size)
                }
                val startCol = when {
                    dCol > 0 -> random.nextInt(size - word.length + 1)
                    dCol < 0 -> random.nextInt(size - word.length + 1) + word.length - 1
                    else -> random.nextInt(size)
                }

                if (canPlaceWord(charGrid, size, word, startRow, startCol, dRow, dCol)) {
                    val wordPositions = mutableListOf<GridPosition>()
                    for (i in word.indices) {
                        val r = startRow + dRow * i
                        val c = startCol + dCol * i
                        charGrid[r][c] = word[i]
                        wordPositions.add(GridPosition(r, c))
                    }
                    placements.add(WordPlacement(word, wordPositions, dRow, dCol))
                    wordsPlaced++
                    placed = true
                }
            }
        }

        // 4. Fill remaining cells with random uppercase letters
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (charGrid[r][c] == ' ') {
                    charGrid[r][c] = ('A' + random.nextInt(26))
                }
            }
        }

        // 5. Convert CharArray to List<List<GridCell>>
        val cellGrid = List(size) { r ->
            List(size) { c ->
                GridCell(
                    position = GridPosition(r, c),
                    char = charGrid[r][c]
                )
            }
        }

        return GenerationResult(cellGrid, placements)
    }

    private fun canPlaceWord(
        grid: Array<CharArray>,
        size: Int,
        word: String,
        startRow: Int,
        startCol: Int,
        dRow: Int,
        dCol: Int
    ): Boolean {
        for (i in word.indices) {
            val r = startRow + dRow * i
            val c = startCol + dCol * i

            // Out of bounds safety checks
            if (r !in 0 until size || c !in 0 until size) {
                return false
            }

            // Allowed ONLY if grid space is empty OR matches exact character
            val currentGridChar = grid[r][c]
            if (currentGridChar != ' ' && currentGridChar != word[i]) {
                return false
            }
        }
        return true
    }
}
