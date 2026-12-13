package personal.todolist.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import personal.todolist.models.Task;
import personal.todolist.repositories.TaskRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldReturnAllTasks() {
        List<Task> tasks = List.of(new Task(1L, "Test", false), new Task(2L, "Test", true));
        Sort sortById = Sort.by(Sort.Direction.ASC, "id");
        when(taskRepository.findAll(sortById)).thenReturn(tasks);

        List<Task> result = taskService.getAllTasks();

        verify(taskRepository).findAll(sortById);
        assertEquals(2, result.size());
        assertEquals(1L, result.getFirst().getId());
        assertEquals("Test", result.getLast().getName());
        assertTrue(result.getLast().isCompleted());
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoTasks() {
        Sort sortById = Sort.by(Sort.Direction.ASC, "id");
        when(taskRepository.findAll(sortById)).thenReturn(Collections.emptyList());

        List<Task> emptyList = taskService.getAllTasks();

        verify(taskRepository).findAll(sortById);
        assertEquals(0, emptyList.size());
    }

    @Test
    void shouldCreateNewTask() {
        Task task = new Task(1L, "Test", false);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task saved = taskService.createTask("Test");

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(taskCaptor.capture());

        Task captured = taskCaptor.getValue();
        assertNull(captured.getId());
        assertEquals("Test", captured.getName());
        assertFalse(captured.isCompleted());

        assertEquals(1L, saved.getId());
        assertEquals("Test", saved.getName());
        assertFalse(saved.isCompleted());
    }

    @Test
    void shouldDeleteTaskById() {
        Long id = 5L;
        doNothing().when(taskRepository).deleteById(id);

        taskService.deleteTask(id);

        verify(taskRepository).deleteById(id);
    }

    @Test
    void shouldToggleCompletionFromFalseToTrueIfTaskExists() {
        Task task = new Task(1L, "Test", false);
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        taskService.toggleTask(task.getId());

        verify(taskRepository).findById(task.getId());
        verify(taskRepository).save(task);
        assertTrue(task.isCompleted());
    }

    @Test
    void shouldToggleCompletionFromTrueToFalseIfTaskExists() {
        Task task = new Task(1L, "Test", true);
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        taskService.toggleTask(task.getId());

        verify(taskRepository).findById(task.getId());
        verify(taskRepository).save(task);
        assertFalse(task.isCompleted());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenTogglingNonExistentTask() {
        Long missingId = 999L;
        when(taskRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> taskService.toggleTask(missingId));

        verify(taskRepository).findById(missingId);
        verify(taskRepository, never()).save(any(Task.class));
    }
}