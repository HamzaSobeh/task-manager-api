package com.TaskManager.TaskManager.service;

import com.TaskManager.TaskManager.dto.task.CreateTaskRequest;
import com.TaskManager.TaskManager.dto.task.TaskResponse;
import com.TaskManager.TaskManager.dto.task.UpdateTaskRequest;
import com.TaskManager.TaskManager.model.TaskStatus;

import java.util.List;

public interface TaskService {

    List<TaskResponse> getAllTasks(String username);

    TaskResponse getTaskById(Long id, String username);

    TaskResponse createTask(CreateTaskRequest request, String username);

    TaskResponse updateTask(Long id, UpdateTaskRequest request, String username);

    void deleteTask(Long id, String username);

    List<TaskResponse> getTasksByStatus(String username, TaskStatus status);

    List<TaskResponse> searchTasksByTitle(String username, String keyword);
}