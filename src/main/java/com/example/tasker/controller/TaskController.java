package com.example.tasker.controller;

import com.example.tasker.auth.TaskMessageResponse;
import com.example.tasker.model.auth.User;
import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import com.example.tasker.service.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Task CRUD", description = "CRUD for tasks. auth user only")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskMessageResponse> createTask(@RequestBody Task task,
                                                          @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(201).body(taskService.createTask(task, currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskMessageResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.status(200).body(taskService.getTaskById(id));
    }

    @GetMapping
    public ResponseEntity<List<TaskView>> getAllTasks(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) Long authorId) {
        return ResponseEntity.status(200).body(taskService.getTasks(status, assigneeId, authorId));
    }
    @GetMapping("/whoami")
    public String whoAmI(@AuthenticationPrincipal Object principal) {
        if (principal instanceof Jwt jwt) {
            return "Keycloak User: " + jwt.getClaimAsString("preferred_username");
        }
        return "Internal User: " + principal.toString();
    }

    @PreAuthorize("@taskSecurity.isAuthorOrAdmin(#id, authentication.principal)")
    @PutMapping("/{id}")
    public ResponseEntity<TaskMessageResponse> updateTask(@PathVariable Long id,
                                                          @RequestBody Task task,
                                                          @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(200).body(taskService.updateTask(id, task, currentUser));
    }

    @PreAuthorize("@taskSecurity.isAuthorOrAdmin(#id, authentication.principal)")
    @DeleteMapping("/{id}")
    public ResponseEntity<TaskMessageResponse> deleteTask(@PathVariable Long id,
                                                          @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(204).body(taskService.deleteTask(id, currentUser));
    }
}
