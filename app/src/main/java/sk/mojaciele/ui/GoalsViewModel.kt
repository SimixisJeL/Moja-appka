package sk.mojaciele.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import sk.mojaciele.MojeCieleApp
import sk.mojaciele.data.GoalEntity
import sk.mojaciele.data.GoalRepository
import sk.mojaciele.data.LogEntry
import sk.mojaciele.widget.GoalsWidget

data class GoalUiModel(
    val id: String,
    val name: String,
    val category: String,
    val colorTag: String,
    val target: Int,
    val current: Int,
    val remaining: Int,
    val unit: String,
    val unitSingular: String,
    val inputType: String,
    val percent: Int,
    val dailyNeeded: Double,
)

data class GoalsUiState(
    val goals: List<GoalUiModel> = emptyList(),
    val daysRemaining: Int = 100,
    val totalDays: Int = 100,
    val selectedGoal: GoalUiModel? = null,
    val selectedGoalLogs: List<LogEntry> = emptyList(),
)

class GoalsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo: GoalRepository = (app as MojeCieleApp).repository

    private val _selectedGoalId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<GoalsUiState> = combine(
        repo.allGoals,
        _selectedGoalId.flatMapLatest { id ->
            if (id != null) repo.getLogEntries(id) else flowOf(emptyList())
        },
        _selectedGoalId
    ) { goals, logs, selectedId ->
        val daysLeft = getDaysRemaining()
        val totalDays = getTotalDays()
        val models = goals.map { it.toUiModel(daysLeft) }

        GoalsUiState(
            goals = models,
            daysRemaining = daysLeft,
            totalDays = totalDays,
            selectedGoal = models.find { it.id == selectedId },
            selectedGoalLogs = logs,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GoalsUiState())

    init {
        viewModelScope.launch { repo.initSeedIfNeeded() }
    }

    fun selectGoal(goalId: String?) {
        _selectedGoalId.value = goalId
    }

    fun incrementGoal(goalId: String) {
        viewModelScope.launch {
            repo.incrementGoal(goalId)
            updateWidget()
        }
    }

    fun addToGoal(goalId: String, amount: Double) {
        viewModelScope.launch {
            repo.addToGoal(goalId, amount)
            updateWidget()
        }
    }

    fun deleteLog(logId: Long, goalId: String, amount: Double) {
        viewModelScope.launch {
            repo.deleteLogAndUpdate(logId, goalId, amount)
            updateWidget()
        }
    }

    private suspend fun updateWidget() {
        GoalsWidget().updateAll(getApplication())
    }

    private fun getDaysRemaining(): Int {
        val now = System.currentTimeMillis()
        val deadline = repo.deadlineMillis
        return ((deadline - now) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)
    }

    private fun getTotalDays(): Int {
        val start = repo.startMillis
        val deadline = repo.deadlineMillis
        return ((deadline - start) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(1)
    }

    private fun GoalEntity.toUiModel(daysLeft: Int): GoalUiModel {
        val remaining = (target - current).coerceAtLeast(0)
        val percent = if (target > 0) ((current.toFloat() / target) * 100).toInt().coerceIn(0, 100) else 0
        val daily = if (daysLeft > 0) remaining.toDouble() / daysLeft else remaining.toDouble()

        return GoalUiModel(
            id = id,
            name = name,
            category = category,
            colorTag = colorTag,
            target = target,
            current = current,
            remaining = remaining,
            unit = unit,
            unitSingular = unitSingular,
            inputType = inputType,
            percent = percent,
            dailyNeeded = daily,
        )
    }
}
