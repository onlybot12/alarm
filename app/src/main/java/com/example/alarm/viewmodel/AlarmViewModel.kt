package com.example.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.data.AlarmEntity
import com.example.alarm.data.AlarmRepository
import com.example.alarm.data.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlarmFormState(
    val hour: Int = 7,
    val minute: Int = 0,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: Set<Int> = emptySet(),
    val vibrate: Boolean = true
)

class AlarmViewModel(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    val alarms = repository.observeAlarms().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _form = MutableStateFlow(AlarmFormState())
    val form: StateFlow<AlarmFormState> = _form.asStateFlow()

    fun updateForm(transform: (AlarmFormState) -> AlarmFormState) {
        _form.value = transform(_form.value)
    }

    fun loadAlarm(alarmId: Long) {
        if (alarmId <= 0L) return
        viewModelScope.launch {
            repository.getAlarmById(alarmId)?.let { alarm ->
                _form.value = AlarmFormState(
                    hour = alarm.hour,
                    minute = alarm.minute,
                    label = alarm.label,
                    isEnabled = alarm.isEnabled,
                    repeatDays = alarm.repeatDays,
                    vibrate = alarm.vibrate
                )
            }
        }
    }

    fun saveAlarm(editingId: Long?, onDone: () -> Unit) {
        viewModelScope.launch {
            val entity = AlarmEntity(
                id = editingId ?: 0,
                hour = form.value.hour,
                minute = form.value.minute,
                label = form.value.label,
                isEnabled = form.value.isEnabled,
                repeatDays = form.value.repeatDays,
                vibrate = form.value.vibrate
            )

            val id = if (editingId == null) {
                repository.insertAlarm(entity)
            } else {
                repository.updateAlarm(entity)
                editingId
            }

            repository.getAlarmById(id)?.let { scheduler.schedule(it) }
            onDone()
            _form.value = AlarmFormState()
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = enabled)
            repository.updateAlarm(updated)
            if (enabled) scheduler.schedule(updated) else scheduler.cancel(updated.id)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
            scheduler.cancel(alarm.id)
        }
    }
}

class AlarmViewModelFactory(
    private val repository: AlarmRepository,
    private val scheduler: AlarmScheduler
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AlarmViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AlarmViewModel(repository, scheduler) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
