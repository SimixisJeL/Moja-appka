package sk.mojaciele

import android.app.Application
import sk.mojaciele.data.GoalRepository

class MojeCieleApp : Application() {
    lateinit var repository: GoalRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = GoalRepository(this)
    }
}
