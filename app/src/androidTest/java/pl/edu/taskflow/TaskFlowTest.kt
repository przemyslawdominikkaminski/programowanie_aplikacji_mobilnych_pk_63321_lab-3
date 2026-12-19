package pl.edu.taskflow

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import pl.edu.taskflow.model.TaskPriority
import pl.edu.taskflow.ui.navigation.*
import pl.edu.taskflow.ui.screens.AddTaskScreen
import androidx.navigation.toRoute

class TaskFlowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun addTaskScreen_isolatedTest_invokesCallbackWithFormData() {
        var savedTitle = ""
        var savedPriority: TaskPriority? = null

        composeTestRule.setContent {
            AddTaskScreen(
                onSaveTask = { title, priority ->
                    savedTitle = title
                    savedPriority = priority
                },
                onBack = {}
            )
        }

        composeTestRule.onNodeWithTag("input_task_title").performTextInput("Kupić kawę")
        composeTestRule.onNodeWithText("Wysoki").performClick()
        composeTestRule.onNodeWithTag("btn_save_task").performClick()

        assertEquals("Kupić kawę", savedTitle)
        assertEquals(TaskPriority.HIGH, savedPriority)
    }

    @Test
    fun navigationFlow_addTaskAndNavigateToDetails() {
        lateinit var navController: TestNavHostController

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            TaskFlowApp(navController = navController)
        }

        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<TasksListRoute>() == true)

        // dodanie zadania
        composeTestRule.onNodeWithTag("fab_add_task").performClick()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<AddTaskRoute>() == true)
        composeTestRule.onNodeWithTag("nav_tab_stats").assertDoesNotExist()
        composeTestRule.onNodeWithTag("input_task_title").performTextInput("Testowy wpis E2E")
        composeTestRule.onNodeWithTag("btn_save_task").performClick()
        // powrót na listę
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<TasksListRoute>() == true)
        composeTestRule.onNodeWithText("Testowy wpis E2E").assertIsDisplayed()
        // szczegóły nowego zadania
        composeTestRule.onNodeWithText("Testowy wpis E2E").performClick()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<TaskDetailsRoute>() == true)
        val args = navController.currentBackStackEntry?.toRoute<TaskDetailsRoute>()
        assertTrue(args?.taskId?.isNotBlank() == true)
        composeTestRule.onNodeWithText("Testowy wpis E2E").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_delete_task").assertIsDisplayed()
        // powrót i przejście do statystyk
        composeTestRule.onNodeWithContentDescription("Wróć").performClick()
        composeTestRule.onNodeWithTag("nav_tab_stats").performClick()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<StatsRoute>() == true)
        composeTestRule.onNodeWithText("Wszystkie zadania: 3").assertIsDisplayed()
    }
}
