package com.example.tasker.service;

import com.example.tasker.auth.TaskMessageResponse;
import com.example.tasker.core.Messages;
import com.example.tasker.model.auth.User;
import com.example.tasker.model.core.Status;
import com.example.tasker.model.core.Task;
import com.example.tasker.model.core.TaskView;
import com.example.tasker.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskMessageResponse createTask(Task task, User author) {
        task.setAuthor(author);
        Task saved = taskRepository.save(task);
        TaskView view = new TaskView(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getAuthor().getId(), saved.getAuthor().getUsername());
        return new TaskMessageResponse(Messages.TASK_CREATED, view);
    }

    public TaskMessageResponse getTaskById(Long id) {
        Optional<TaskView> byId = taskRepository.findViewById(id);
        return byId
                .map(task -> new TaskMessageResponse(Messages.TASK_FOUND, task))
                .orElseGet(() -> new TaskMessageResponse(Messages.TASK_NOT_FOUND, null));
    }

    public List<TaskView> getTasks(Status status, Long assigneeId, Long authorId) {
        return taskRepository.findByFilters(status, assigneeId, authorId);
    }

    @Transactional
    public TaskMessageResponse updateTask(Long id, Task taskDetails, User currentUser) {
        Optional<Task> byId = taskRepository.findById(id);
        if (byId.isEmpty()) {
            return new TaskMessageResponse(Messages.TASK_NOT_FOUND, null);
        }
        Task task = byId.get();
        task.setTitle(taskDetails.getTitle());
        task.setDescription(taskDetails.getDescription());
        task.setStatus(taskDetails.getStatus());
        task.setPriority(taskDetails.getPriority());
        task.setAssignee(taskDetails.getAssignee());
        Task saved = taskRepository.save(task);
        TaskView view = new TaskView(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getAuthor().getId(), saved.getAuthor().getUsername());

        return new TaskMessageResponse(Messages.TASK_UPDATED, view);
    }

    @Transactional
    public TaskMessageResponse deleteTask(Long id, User currentUser) {
        Optional<Task> byId = taskRepository.findById(id);
        if (byId.isEmpty()) {
            return new TaskMessageResponse(Messages.TASK_NOT_FOUND, null);
        }
        taskRepository.delete(byId.get());
        return new TaskMessageResponse(Messages.TASK_DELETED, null);
    }

}