package studio.csd.modeview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.csd.TomatoUiState

class TomatoModelView : ViewModel() {
//    如果只修改属性  StateFlow 不知道你修改了对象内部的属性。
//    StateFlow 观察的是状态值，不是对象内部的每一个属性。
    private val _uiState = MutableStateFlow(TomatoUiState())
    //拿取状态
    val uiState = _uiState.asStateFlow()

    private var timerJob: Job? = null
    // 选择专注时长
    fun selectTime(minutes: Int) {
        pause()
        val seconds = minutes * 60
        _uiState.update {
            it.copy(
                totalTime = seconds,
                remainingTime = seconds,
                isRunning = false
            )
        }
    }

    // 开始计时
    fun start() {
        if (_uiState.value.isRunning) return
        if (_uiState.value.remainingTime <= 0) return

        _uiState.update {
            it.copy(isRunning = true)
        }

        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingTime > 0) {
                delay(1000)

                _uiState.update {
                    it.copy(
                        remainingTime = (it.remainingTime - 1)
                            .coerceAtLeast(0)
                    )
                }
            }

            _uiState.update {
                it.copy(isRunning = false)
            }
        }
    }

    // 暂停计时
    fun pause() {
        timerJob?.cancel()
        timerJob = null

        _uiState.update {
            it.copy(isRunning = false)
        }
    }

    // 重置计时
    fun reset() {
        pause()

        _uiState.update {
            it.copy(
                remainingTime = it.totalTime,
                isRunning = false
            )
        }
    }
}