package sk.mojaciele.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sk.mojaciele.ui.GoalsViewModel
import sk.mojaciele.ui.components.CountdownHeader
import sk.mojaciele.ui.components.GoalCard
import sk.mojaciele.ui.components.GoalDetailSheet

@Composable
fun GoalsScreen(viewModel: GoalsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state.selectedGoal != null,
        label = "screen",
        transitionSpec = {
            slideInHorizontally { if (targetState) it else -it } + fadeIn() togetherWith
            slideOutHorizontally { if (targetState) -it else it } + fadeOut()
        }
    ) { showDetail ->
        if (showDetail && state.selectedGoal != null) {
            GoalDetailSheet(
                goal = state.selectedGoal!!,
                logs = state.selectedGoalLogs,
                onBack = { viewModel.selectGoal(null) },
                onIncrement = { viewModel.incrementGoal(it) },
                onAddAmount = { id, amount -> viewModel.addToGoal(id, amount) },
                onDeleteLog = { logId, goalId, amount -> viewModel.deleteLog(logId, goalId, amount) },
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                CountdownHeader(
                    daysRemaining = state.daysRemaining,
                    totalDays = state.totalDays,
                )

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(state.goals, key = { _, g -> g.id }) { _, goal ->
                        GoalCard(
                            goal = goal,
                            onClick = { viewModel.selectGoal(goal.id) },
                        )
                    }
                    // Bottom spacer for safe area
                    item { Spacer(Modifier.height(32.dp)) }
                }
            }
        }
    }
}
