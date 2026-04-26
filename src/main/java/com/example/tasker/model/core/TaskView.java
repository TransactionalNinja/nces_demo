package com.example.tasker.model.core;

public record TaskView(
        Long id,
        String title,
        Status status,
        Long authorId,
        String authorName
) {}