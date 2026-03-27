package sk.mojaciele.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val colorTag: String,   // "work", "personal", "pro", "money"
    val target: Int,
    val current: Int = 0,
    val unit: String,
    val unitSingular: String,
    val inputType: String   // "increment" or "log"
)
