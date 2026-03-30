package com.TaskManager.TaskManager.service.impl;

import com.TaskManager.TaskManager.model.Task;
import com.TaskManager.TaskManager.model.TaskStatus;
import com.TaskManager.TaskManager.model. User;
import com.TaskManager.TaskManager.repository.TaskRepository;
import com.TaskManager.TaskManager.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> getAllTasksByUser(User user) {
        return taskRepository.findByUser(user);
    }

    @Override
    public Task getTaskByIdAndUser(Long id, User user) {
        return taskRepository.findByIdAndUser(id, user).orElseThrow(() -> new RuntimeException("Task not found."));
    }

    @Override
    public Task createTask(Task task, User user) {
        task.setUser(user);
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(Long id, Task updatedTask, User user) {
        Task existingTask = getTaskByIdAndUser(id, user);

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setPriority(updatedTask.getPriority());

        return taskRepository.save(existingTask);
    }

    public void deleteTask(Long id, User user) {
        Task task = getTaskByIdAndUser(id, user);
        taskRepository.delete(task);
    }

    @Override
    public List<Task> getTasksByStatus(User user, TaskStatus status) {
        return taskRepository.findByUserAndStatus(user, status);
    }

    @Override
    public List<Task> searchTasksByTitle(User user, String keyword) {
        return taskRepository.findByUserAndTitleContainingIgnoreCase(user, keyword);
    }
}
