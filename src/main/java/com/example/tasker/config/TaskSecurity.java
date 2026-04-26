package com.example.tasker.config;

import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;
import com.example.tasker.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("taskSecurity")
@RequiredArgsConstructor
public class TaskSecurity {
    private final TaskRepository taskRepository;

    public boolean isAuthorOrAdmin(Long taskId, User currentUser) {
        if (currentUser.getRole().equals(Role.ADMIN)) {
            return true;
        }
        return taskRepository.findById(taskId)
                .map(task -> task.getAuthor().getId().equals(currentUser.getId()))
                .orElse(false);
    }
}