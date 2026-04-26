package com.example.tasker.repository;


import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    @Query("SELECT new com.example.tasker.model.core.TaskView(t.id, t.title, t.status, t.author.id, t.author.username) " +
            "FROM Task t WHERE " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:assigneeId IS NULL OR t.assignee.id = :assigneeId) AND " +
            "(:authorId IS NULL OR t.author.id = :authorId)")
    List<TaskView> findByFilters(Status status, Long assigneeId, Long authorId);

    @Query("SELECT new com.example.tasker.model.core.TaskView(t.id, t.title, t.status, t.author.id, t.author.username) " +
            "FROM Task t WHERE t.id = :id")
    Optional<TaskView> findViewById(Long id);

}
