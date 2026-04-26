package com.example.tasker;

import com.example.tasker.auth.TaskMessageResponse;
import com.example.tasker.core.Messages;
import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;

import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import com.example.tasker.repository.TaskRepository;
import com.example.tasker.repository.UserRepository;
import com.example.tasker.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
public class TaskServiceIntegrationTests {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
        testUser = User.builder()
                .username("dima")
                .password("1234secrter")
                .email("dima@test.com")
                .role(Role.USER).build();

        testUser = userRepository.save(testUser);
    }

    @Test
    void shouldCreateAndRetrieveTaskFromRealPostgres() {
        // Given
        Task newTask = new Task();
        newTask.setTitle("Integration");
        newTask.setDescription("Check if DB works");
        newTask.setStatus(Status.TODO);

        // When
        TaskMessageResponse response = taskService.createTask(newTask, testUser);
        // Then

        assertEquals(Messages.TASK_CREATED, response.getMessage());
        assertThat(response.getView().id()).isNotNull();
        assertEquals("Integration", response.getView().title());

    }

    @Test
    void shouldFilterTasksByStatus() {
        // Given
        Task t1 = new Task(); t1.setTitle("Title1"); t1.setStatus(Status.TODO);
        Task t2 = new Task(); t2.setTitle("Title2"); t2.setStatus(Status.IN_PROGRESS);
        taskService.createTask(t1, testUser);
        taskService.createTask(t2, testUser);

        // When
        List<TaskView> openTasks = taskService.getTasks(Status.TODO, null, null);

        // Then
        assertThat(openTasks).hasSize(1);
        assertThat(openTasks.get(0).status()).isEqualTo(Status.TODO);
    }
}
