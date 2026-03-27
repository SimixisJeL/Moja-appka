package sk.mojaciele.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GoalRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao = db.goalDao()
    private val prefs = context.getSharedPreferences("moje_ciele", Context.MODE_PRIVATE)

    val allGoals: Flow<List<GoalEntity>> = dao.getAllGoals()

    val deadlineMillis: Long
        get() = prefs.getLong("deadline", System.currentTimeMillis() + 100L * 24 * 60 * 60 * 1000)

    val startMillis: Long
        get() = prefs.getLong("start_date", System.currentTimeMillis())

    fun getLogEntries(goalId: String): Flow<List<LogEntry>> = dao.getLogEntries(goalId)

    suspend fun initSeedIfNeeded() {
        if (dao.getGoalCount() == 0) {
            // Set deadline: 100 days from now
            val now = System.currentTimeMillis()
            prefs.edit()
                .putLong("start_date", now)
                .putLong("deadline", now + 100L * 24 * 60 * 60 * 1000)
                .apply()

            val defaults = listOf(
                GoalEntity("clients", "Získať 10 klientov pre webstránky", "Pracovný", "work", 10, 0, "klientov", "klient", "increment"),
                GoalEntity("testop", "Získať 50 platiacich firiem v Testop", "Pracovný", "pro", 50, 0, "firiem", "firma", "increment"),
                GoalEntity("kcal", "Spáliť 70 000 kcal", "Osobný", "personal", 70000, 0, "kcal", "kcal", "log"),
                GoalEntity("kockaci", "Získať 10 000€ pre Kockáčov", "Profesionálny", "money", 10000, 0, "€", "€", "log"),
            )
            defaults.forEach { dao.insertGoal(it) }
        }
    }

    suspend fun incrementGoal(goalId: String) {
        val goal = dao.getGoalById(goalId) ?: return
        dao.updateCurrent(goalId, goal.current + 1)
        dao.insertLogEntry(LogEntry(goalId = goalId, amount = 1.0))
    }

    suspend fun addToGoal(goalId: String, amount: Double) {
        val goal = dao.getGoalById(goalId) ?: return
        dao.updateCurrent(goalId, goal.current + amount.toInt())
        dao.insertLogEntry(LogEntry(goalId = goalId, amount = amount))
    }

    suspend fun deleteLogAndUpdate(logEntryId: Long, goalId: String, amount: Double) {
        val goal = dao.getGoalById(goalId) ?: return
        dao.deleteLogEntry(logEntryId)
        val newCurrent = (goal.current - amount.toInt()).coerceAtLeast(0)
        dao.updateCurrent(goalId, newCurrent)
    }

    fun setDeadline(millis: Long) {
        prefs.edit().putLong("deadline", millis).apply()
    }
}
