package sk.mojaciele.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "log_entries")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)
