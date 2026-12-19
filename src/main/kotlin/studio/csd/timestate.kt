package studio.csd

data class TomatoUiState(
    val totalTime: Int = 15 * 60,
    val remainingTime: Int = 15 * 60,
    val isRunning: Boolean = false
)