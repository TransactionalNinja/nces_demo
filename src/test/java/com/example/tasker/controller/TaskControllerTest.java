package com.example.tasker.controller;

import com.example.tasker.auth.TaskMessageResponse;
import com.example.tasker.config.JwtRequestFilter;
import com.example.tasker.core.Messages;
import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import com.example.tasker.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TaskController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {JwtRequestFilter.class}))
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public TaskService taskService() {
            return Mockito.mock(TaskService.class);
        }
    }

    @Autowired
    private TaskService taskService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void createTask_ShouldReturn200() throws Exception {
        Task task = new Task();
        task.setTitle("Test Task");

        mockMvc.perform(post("/api/tasks")
                        .with(csrf()) // Важно, если включена защита от CSRF
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser
    void getTask_ShouldReturnTask() throws Exception {
        Long taskId = 1L;
        TaskView view = new TaskView(taskId, "name", Status.DONE, 1L, "author");
        when(taskService.getTaskById(taskId))
                .thenReturn(new TaskMessageResponse(Messages.TASK_FOUND, view));

        mockMvc.perform(get("/api/tasks/{id}", taskId).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(view)))
                .andExpect(status().isOk());
    }

    @Test
    void getAllTasks_WithoutAuth_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void updateTask_ShouldReturn200() throws Exception {
        Long taskId = 1L;
        Task task = new Task();
        task.setTitle("Updated Title");

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isOk());
    }
}