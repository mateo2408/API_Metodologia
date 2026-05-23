package com.metodos.todoapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.metodos.todoapi.dto.TaskRequest;
import com.metodos.todoapi.dto.TaskResponse;
import com.metodos.todoapi.exception.ResourceNotFoundException;
import com.metodos.todoapi.model.Task;
import com.metodos.todoapi.model.TaskStatus;
import com.metodos.todoapi.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private TaskRequest taskRequest;

    @BeforeEach
    void setUp() {
        task = Task.builder()
                .id(1L)
                .title("Estudiar Metodologías")
                .description("Repasar patrones de arquitectura")
                .status(TaskStatus.PENDING)
                .dueDate(LocalDateTime.now().plusDays(2))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        taskRequest = TaskRequest.builder()
                .title("Estudiar Metodologías")
                .description("Repasar patrones de arquitectura")
                .status(TaskStatus.PENDING)
                .dueDate(task.getDueDate())
                .build();
    }

    @Test
    void createTask_ShouldReturnSavedTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse result = taskService.createTask(taskRequest);

        assertNotNull(result);
        assertEquals(task.getId(), result.getId());
        assertEquals(task.getTitle(), result.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTaskById_WhenIdExists_ShouldReturnTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponse result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Estudiar Metodologías", result.getTitle());
    }

    @Test
    void getTaskById_WhenIdDoesNotExist_ShouldThrowException() {
        when(taskRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(2L));
    }

    @Test
    void updateTask_WhenIdExists_ShouldReturnUpdatedTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        taskRequest.setTitle("Título Actualizado");
        TaskResponse result = taskService.updateTask(1L, taskRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void deleteTask_WhenIdExists_ShouldDelete() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).delete(task);
    }
}
