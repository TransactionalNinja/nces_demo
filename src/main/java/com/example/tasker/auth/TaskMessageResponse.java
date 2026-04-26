package com.example.tasker.auth;

import com.example.tasker.model.core.TaskView;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class TaskMessageResponse extends MessageResponse {
    private final TaskView view;
    public TaskMessageResponse(@NotBlank String message, TaskView view) {
        super(message);
        this.view = view;
    }
}
