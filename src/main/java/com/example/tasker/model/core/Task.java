package com.example.tasker.model.core;

import com.example.tasker.model.auth.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Data
@Schema(description = "Сущность задачи")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Уникальный идентификатор", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Заголовок задачи", example = "Выполнить тестовое", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "Подробное описание задачи", example = "Выполнить тестовое красиво чтоб зарабатывать 3000$", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String description;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Текущий статус выполнения", example = "IN_PROGRESS", allowableValues = {"TODO", "IN_PROGRESS", "DONE"})
    private Status status = Status.TODO;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Приоритет важности", example = "HIGH", allowableValues = {"LOW", "MEDIUM", "HIGH"})
    private Priority priority = Priority.MEDIUM;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    @Schema(description = "Создатель задачи (только чтение)", accessMode = Schema.AccessMode.READ_ONLY)
    private User author;

    @ManyToOne
    @JoinColumn(name = "assignee_id")
    @Schema(description = "Исполнитель задачи", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private User assignee;

    @CreationTimestamp
    @Schema(description = "Дата и время создания", example = "2026-04-23T21:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Schema(description = "Дата и время последнего обновления", example = "2026-04-23T21:30:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updatedAt;
}
