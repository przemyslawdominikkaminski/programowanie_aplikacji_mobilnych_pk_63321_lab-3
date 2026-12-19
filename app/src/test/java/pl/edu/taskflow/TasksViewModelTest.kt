package pl.edu.taskflow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import pl.edu.taskflow.model.TaskPriority
import pl.edu.taskflow.ui.viewmodel.TasksViewModel

class TasksViewModelTest {

    private lateinit var viewModel: TasksViewModel

    @Before
    fun setup() {
        viewModel = TasksViewModel()
    }

    @Test
    fun addTask_withBlankTitle_doesNotChangeTaskList() {
        val initialSize = viewModel.uiState.value.tasks.size
        viewModel.addTask("", TaskPriority.HIGH)
        viewModel.addTask("   ", TaskPriority.HIGH)
        assertEquals(initialSize, viewModel.uiState.value.tasks.size)
    }

    @Test
    fun addTask_withValidTitle_addsTaskAndUpdatesTotalCount() {
        val initialCount = viewModel.uiState.value.totalCount
        viewModel.addTask("Nowe zadanie", TaskPriority.HIGH)

        val state = viewModel.uiState.value
        assertEquals(initialCount + 1, state.totalCount)
        assertEquals("Nowe zadanie", state.tasks.last().title)
        assertEquals(TaskPriority.HIGH, state.tasks.last().priority)
    }

    @Test
    fun toggleTaskCompleted_updatesCompletedCountAndPercentage() {
        // na starcie ukończone jest 1 z 2 zadań
        assertEquals(50, viewModel.uiState.value.completionPercentage)

        viewModel.toggleTaskCompleted("2")

        assertEquals(2, viewModel.uiState.value.completedCount)
        assertEquals(100, viewModel.uiState.value.completionPercentage)
    }

    @Test
    fun deleteTask_removesTaskFromState() {
        viewModel.deleteTask("1")

        assertNull(viewModel.getTaskById("1"))
        assertEquals(1, viewModel.uiState.value.totalCount)
    }
}
