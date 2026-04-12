package com.TaskManager.TaskManager.service.impl;

import com.TaskManager.TaskManager.dto.task.CreateTaskRequest;
import com.TaskManager.TaskManager.dto.task.TaskResponse;
import com.TaskManager.TaskManager.dto.task.UpdateTaskRequest;
import com.TaskManager.TaskManager.exception.BadRequestException;
import com.TaskManager.TaskManager.exception.ForbiddenException;
import com.TaskManager.TaskManager.exception.ResourceNotFoundException;
import com.TaskManager.TaskManager.model.Task;
import com.TaskManager.TaskManager.model.TaskPriority;
import com.TaskManager.TaskManager.model.TaskStatus;
import com.TaskManager.TaskManager.model.User;
import com.TaskManager.TaskManager.repository.TaskRepository;
import com.TaskManager.TaskManager.repository.UserRepository;
import com.TaskManager.TaskManager.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TaskResponse> getAllTasks(String username) {
        User user = getUserByUsername(username);
        return taskRepository.findByUser(user).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TaskResponse getTaskById(Long id, String username) {
        return mapToResponse(getOwnedTask(id, username));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TaskResponse createTask(CreateTaskRequest request, String username) {
        User user = getUserByUsername(username);

        Task task = new Task();
        applyTaskRequest(task, request.getTitle(), request.getDescription(), request.getStatus(), request.getPriority());
        task.setUser(user);

        Task savedTask = taskRepository.save(task);
        log.info("Created task: taskId={}, username={}", savedTask.getId(), username);
        return mapToResponse(savedTask);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TaskResponse updateTask(Long id, UpdateTaskRequest request, String username) {
        Task task = getOwnedTask(id, username);
        applyTaskRequest(task, request.getTitle(), request.getDescription(), request.getStatus(), request.getPriority());

        Task updatedTask = taskRepository.save(task);
        log.info("Updated task: taskId={}, username={}", updatedTask.getId(), username);
        return mapToResponse(updatedTask);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public void deleteTask(Long id, String username) {
        Task task = getOwnedTask(id, username);
        taskRepository.delete(task);
        log.info("Deleted task: taskId={}, username={}", id, username);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TaskResponse> getTasksByStatus(String username, TaskStatus status) {
        User user = getUserByUsername(username);
        return taskRepository.findByUserAndStatus(user, status).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<TaskResponse> searchTasksByTitle(String username, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BadRequestException("Search title is required");
        }

        User user = getUserByUsername(username);
        return taskRepository.findByUserAndTitleContainingIgnoreCase(user, keyword.trim()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Task getOwnedTask(Long id, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("You are not allowed to access this task");
        }
        return task;
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getUser().getId(),
                task.getUser().getUsername(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private void applyTaskRequest(
            Task task,
            String title,
            String description,
            TaskStatus status,
            TaskPriority priority
    ) {
        task.setTitle(title.trim());
        task.setDescription(description == null || description.isBlank() ? null : description.trim());
        task.setStatus(status != null ? status : TaskStatus.TODO);
        task.setPriority(priority != null ? priority : TaskPriority.MEDIUM);
    }
}
