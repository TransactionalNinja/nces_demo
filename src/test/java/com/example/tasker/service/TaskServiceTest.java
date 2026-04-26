package com.example.tasker.service;

import com.example.tasker.auth.TaskMessageResponse;
import com.example.tasker.core.Messages;
import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;
import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.tasker.repository.TaskRepository;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private User adminUser;
    private User regularUser;
    private Task task;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setRole(Role.ADMIN);

        regularUser = new User();
        regularUser.setId(2L);
        regularUser.setRole(Role.USER);

        task = new Task();
        task.setId(10L);
        task.setAuthor(regularUser);
        task.setTitle("Original Title");
    }


    @Test
    void createTask_ShouldSetAuthorAndSave() {
        task.setAuthor(adminUser);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskMessageResponse response = taskService.createTask(new Task(), adminUser);

        assertEquals(Messages.TASK_CREATED, response.getMessage());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTaskById_WhenTaskExists_ShouldReturnTask() {
        when(taskRepository.findViewById(10L)).thenReturn(Optional.of(new TaskView(10L,"",Status.TODO, 10L, "")));

        TaskMessageResponse response = taskService.getTaskById(10L);

        assertEquals(10L, response.getView().id());
    }

    @Test
    void getTaskById_WhenNotExists_ShouldThrowException() {
        when(taskRepository.findViewById(99L)).thenReturn(Optional.empty());

        TaskMessageResponse response = taskService.getTaskById(99L);
        assertEquals(Messages.TASK_NOT_FOUND, response.getMessage());

    }

    @Test
    void updateTask_ByAuthor_ShouldSuccess() {
        Task details = new Task();
        details.setTitle("New Title");
        details.setStatus(Status.IN_PROGRESS);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskMessageResponse response = taskService.updateTask(10L, details, regularUser);

        assertEquals("New Title", response.getView().title());
        assertEquals(Messages.TASK_UPDATED, response.getMessage());
        verify(taskRepository).save(task);
    }

    @Test
    void updateTask_NotByAuthor_ShouldFailed() {
        Task details = new Task();
        details.setTitle("New Title");
        details.setStatus(Status.IN_PROGRESS);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        User other = User.builder().username("other").role(Role.USER).password("123zxc^%%").email("optest@test.com").build();

        TaskMessageResponse response = taskService.updateTask(10L, details, other);

        assertEquals("New Title", response.getView().title());
        assertEquals(Messages.TASK_UPDATED, response.getMessage());
        verify(taskRepository).save(task);
    }

    @Test
    void updateTask_ByAdmin_ShouldSuccess() {
        Task details = new Task();
        details.setTitle("Admin Edit");

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskMessageResponse response = taskService.updateTask(10L, details, adminUser);
        assertEquals("Admin Edit", response.getView().title());
        assertEquals(Messages.TASK_UPDATED, response.getMessage());
    }

    @Test
    void deleteTask_ByAuthor_ShouldInvokeDelete() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        taskService.deleteTask(10L, regularUser);

        verify(taskRepository).delete(task);
    }
}