package com.example.domain.model

sealed class GameEvent {
    data class StartDrag(val cell: GridCell) : GameEvent()
    data class HoverCell(val cell: GridCell) : GameEvent()
    object EndDrag : GameEvent()
    object UseHint : GameEvent()
    object TogglePause : GameEvent()
    object ResetLevel : GameEvent()
    object DismissMessage : GameEvent()
    object TimerFinished : GameEvent()
    object WatchAdForExtraTimeClicked : GameEvent()
    object RewardedExtraTimeEarned : GameEvent()
    object RewardedExtraTimeFailed : GameEvent()
    object RestartAfterTimeUp : GameEvent()
    object ExitAfterTimeUp : GameEvent()
}
