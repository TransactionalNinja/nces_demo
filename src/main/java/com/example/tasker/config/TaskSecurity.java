package com.example.tasker.config;

import com.example.tasker.model.auth.Role;
import com.example.tasker.model.auth.User;
import com.example.tasker.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component("taskSecurity")
@RequiredArgsConstructor
public class TaskSecurity {
    private final TaskRepository taskRepository;

    public boolean isAuthorOrAdmin(Long taskId, Object principal) {
        // 1. Проверяем роль ADMIN (универсально через Authorities)
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return true;
        }

        // 2. Если не админ, проверяем авторство
        return taskRepository.findById(taskId)
                .map(task -> {
                    String authorUsername = task.getAuthor().getUsername(); // Или email, смотря что уникально
                    String currentUsername = extractUsername(principal);

                    return authorUsername != null && authorUsername.equals(currentUsername);
                })
                .orElse(false);
    }

    private String extractUsername(Object principal) {
        if (principal instanceof Jwt jwt) {
            return jwt.getClaimAsString("preferred_username");
        } else if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        return null;
    }
}