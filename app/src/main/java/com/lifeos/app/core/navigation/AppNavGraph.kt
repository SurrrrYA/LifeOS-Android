package com.lifeos.app.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lifeos.app.feature.auth.LoginScreen
import com.lifeos.app.feature.birthdays.BirthdayEditorScreen
import com.lifeos.app.feature.birthdays.BirthdaysScreen
import com.lifeos.app.feature.calendar.CalendarScreen
import com.lifeos.app.feature.calendar.EventEditorScreen
import com.lifeos.app.feature.career.CareerDetailScreen
import com.lifeos.app.feature.career.CareerEditorScreen
import com.lifeos.app.feature.career.CareerScreen
import com.lifeos.app.feature.dashboard.DashboardScreen
import com.lifeos.app.feature.finance.FinanceScreen
import com.lifeos.app.feature.finance.TransactionEditorScreen
import com.lifeos.app.feature.investments.HoldingDetailScreen
import com.lifeos.app.feature.investments.HoldingEditorScreen
import com.lifeos.app.feature.investments.InvestmentsScreen
import com.lifeos.app.feature.insights.InsightsScreen
import com.lifeos.app.feature.learning.LearningEditorScreen
import com.lifeos.app.feature.learning.LearningScreen
import com.lifeos.app.feature.notes.NoteEditorScreen
import com.lifeos.app.feature.notes.NotesScreen
import com.lifeos.app.feature.notifications.NotificationsScreen
import com.lifeos.app.feature.projects.ProjectEditorScreen
import com.lifeos.app.feature.projects.ProjectsScreen
import com.lifeos.app.feature.settings.SettingsScreen
import com.lifeos.app.feature.tasks.TaskEditorScreen
import com.lifeos.app.feature.tasks.TasksScreen
import com.lifeos.app.feature.work.WorkDetailScreen
import com.lifeos.app.feature.work.WorkEditorScreen
import com.lifeos.app.feature.work.WorkScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(180)) +
                scaleIn(initialScale = 0.985f, animationSpec = tween(180))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(120))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(160))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(120)) +
                scaleOut(targetScale = 0.985f, animationSpec = tween(120))
        }
    ) {
        composable(AppRoutes.HOME) {
            DashboardScreen(
                onNavigate = { route -> navController.navigateTopLevel(route) }
            )
        }
        composable(AppRoutes.NOTES) {
            NotesScreen(
                onAddNote = { navController.openScreen(AppRoutes.noteEditor()) },
                onEditNote = { id -> navController.openScreen(AppRoutes.noteEditor(id)) }
            )
        }
        composable(AppRoutes.CALENDAR) {
            CalendarScreen(
                onAddEvent = { navController.openScreen(AppRoutes.eventEditor()) },
                onEditEvent = { id -> navController.openScreen(AppRoutes.eventEditor(id)) }
            )
        }
        composable(AppRoutes.INSIGHTS) {
            InsightsScreen(
                onNavigate = { route -> navController.navigateTopLevel(route) }
            )
        }
        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                onNavigateLogin = {
                    navController.openScreen(AppRoutes.LOGIN)
                }
            )
        }
        composable(AppRoutes.TASKS) {
            TasksScreen(
                onAddTask = { navController.openScreen(AppRoutes.taskEditor()) },
                onEditTask = { id -> navController.openScreen(AppRoutes.taskEditor(id)) }
            )
        }
        composable(AppRoutes.WORK) {
            WorkScreen(
                onAddWork = { navController.openScreen(AppRoutes.workEditor()) },
                onOpenWork = { id -> navController.openScreen(AppRoutes.workDetail(id)) },
                onEditWork = { id -> navController.openScreen(AppRoutes.workEditor(id)) }
            )
        }
        composable(AppRoutes.PROJECTS) {
            ProjectsScreen(
                onAddProject = { navController.openScreen(AppRoutes.projectEditor()) },
                onEditProject = { id -> navController.openScreen(AppRoutes.projectEditor(id)) }
            )
        }
        composable(AppRoutes.BIRTHDAYS) {
            BirthdaysScreen(
                onAddBirthday = { navController.openScreen(AppRoutes.birthdayEditor()) },
                onEditBirthday = { id -> navController.openScreen(AppRoutes.birthdayEditor(id)) }
            )
        }
        composable(AppRoutes.FINANCE) {
            FinanceScreen(
                onAddTransaction = { navController.openScreen(AppRoutes.transactionEditor()) },
                onEditTransaction = { id -> navController.openScreen(AppRoutes.transactionEditor(id)) }
            )
        }
        composable(AppRoutes.LEARNING) {
            LearningScreen(
                onAddTrack = { navController.openScreen(AppRoutes.learningEditor()) },
                onEditTrack = { id -> navController.openScreen(AppRoutes.learningEditor(id)) }
            )
        }
        composable(AppRoutes.CAREER) {
            CareerScreen(
                onAddApplication = { navController.openScreen(AppRoutes.careerEditor()) },
                onEditApplication = { id -> navController.openScreen(AppRoutes.careerEditor(id)) },
                onOpenApplication = { id -> navController.openScreen(AppRoutes.careerDetail(id)) }
            )
        }
        composable(AppRoutes.INVESTMENTS) {
            InvestmentsScreen(
                onAddHolding = { navController.openScreen(AppRoutes.holdingEditor()) },
                onOpenHolding = { id -> navController.openScreen(AppRoutes.holdingDetail(id)) },
                onEditHolding = { id -> navController.openScreen(AppRoutes.holdingEditor(id)) }
            )
        }
        composable(AppRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigateTopLevel(route) }
            )
        }
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.NOTE_EDITOR,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            NoteEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.TASK_EDITOR,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            TaskEditorScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = AppRoutes.WORK_EDITOR,
            arguments = listOf(navArgument("workId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            WorkEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.WORK_DETAIL,
            arguments = listOf(navArgument("workId") { type = NavType.StringType })
        ) {
            WorkDetailScreen(
                onBack = { navController.popBackStack() },
                onEditWork = { id -> navController.openScreen(AppRoutes.workEditor(id)) },
                onEditTask = { id -> navController.openScreen(AppRoutes.taskEditor(id)) }
            )
        }
        composable(
            route = AppRoutes.PROJECT_EDITOR,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            ProjectEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.EVENT_EDITOR,
            arguments = listOf(navArgument("eventId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            EventEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.BIRTHDAY_EDITOR,
            arguments = listOf(navArgument("birthdayId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            BirthdayEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.TRANSACTION_EDITOR,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            TransactionEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.LEARNING_EDITOR,
            arguments = listOf(navArgument("trackId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            LearningEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.CAREER_EDITOR,
            arguments = listOf(navArgument("applicationId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            CareerEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.CAREER_DETAIL,
            arguments = listOf(navArgument("applicationId") { type = NavType.StringType })
        ) {
            CareerDetailScreen(
                onBack = { navController.popBackStack() },
                onEditApplication = { id -> navController.openScreen(AppRoutes.careerEditor(id)) }
            )
        }
        composable(
            route = AppRoutes.HOLDING_EDITOR,
            arguments = listOf(navArgument("holdingId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            HoldingEditorScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = AppRoutes.HOLDING_DETAIL,
            arguments = listOf(navArgument("holdingId") { type = NavType.StringType })
        ) {
            HoldingDetailScreen(
                onBack = { navController.popBackStack() },
                onEditHolding = { id -> navController.openScreen(AppRoutes.holdingEditor(id)) }
            )
        }
    }
}
