package pl.edu.taskflow.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import pl.edu.taskflow.ui.screens.AddTaskScreen
import pl.edu.taskflow.ui.screens.StatsScreen
import pl.edu.taskflow.ui.screens.TaskDetailsScreen
import pl.edu.taskflow.ui.screens.TasksListScreen
import pl.edu.taskflow.ui.viewmodel.TasksViewModel

@Composable
fun TaskFlowApp(
    navController: NavHostController = rememberNavController(),
    tasksViewModel: TasksViewModel = viewModel()
) {
    val uiState by tasksViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.hierarchy?.any {
        it.hasRoute<TasksListRoute>() || it.hasRoute<StatsRoute>()
    } == true

    val navigateToTab: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        modifier = Modifier.testTag("nav_tab_tasks"),
                        selected = currentDestination?.hierarchy?.any { it.hasRoute<TasksListRoute>() } == true,
                        onClick = { navigateToTab(TasksListRoute) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Zadania") },
                        label = { Text("Zadania") }
                    )
                    NavigationBarItem(
                        modifier = Modifier.testTag("nav_tab_stats"),
                        selected = currentDestination?.hierarchy?.any { it.hasRoute<StatsRoute>() } == true,
                        onClick = { navigateToTab(StatsRoute) },
                        icon = { Icon(Icons.Default.Info, contentDescription = "Statystyki") },
                        label = { Text("Statystyki") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TasksListRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<TasksListRoute> {
                TasksListScreen(
                    uiState = uiState,
                    onToggleComplete = { tasksViewModel.toggleTaskCompleted(it) },
                    onFilterChange = { tasksViewModel.setShowOnlyActive(it) },
                    onAddClick = { navController.navigate(AddTaskRoute) },
                    onTaskClick = { taskId -> navController.navigate(TaskDetailsRoute(taskId)) }
                )
            }

            composable<AddTaskRoute> {
                AddTaskScreen(
                    onSaveTask = { title, priority ->
                        tasksViewModel.addTask(title, priority)
                        navController.navigateUp()
                    },
                    onBack = { navController.navigateUp() }
                )
            }

            composable<TaskDetailsRoute>(
                deepLinks = listOf(navDeepLink<TaskDetailsRoute>(basePath = "taskflow://tasks"))
            ) { backStackEntry ->
                val args = backStackEntry.toRoute<TaskDetailsRoute>()
                val task = remember(uiState, args.taskId) { tasksViewModel.getTaskById(args.taskId) }

                TaskDetailsScreen(
                    task = task,
                    onToggleComplete = { id -> tasksViewModel.toggleTaskCompleted(id) },
                    onDeleteTask = { id ->
                        tasksViewModel.deleteTask(id)
                        navController.navigateUp()
                    },
                    onBack = { navController.navigateUp() }
                )
            }

            composable<StatsRoute> {
                StatsScreen(uiState = uiState)
            }
        }
    }
}
