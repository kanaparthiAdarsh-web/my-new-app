package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.model.WordItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBank(
    words: List<WordItem>,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
) {
    QuestWordsPanel(modifier = modifier) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            words.forEach { wordItem ->
                WordChip(
                    word = wordItem.word,
                    isFound = wordItem.isFound,
                    highlightColorId = wordItem.highlightColor,
                    isHinted = false
                )
            }
        }
    }
}
