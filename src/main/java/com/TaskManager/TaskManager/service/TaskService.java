package com.TaskManager.TaskManager.service;

import com.TaskManager.TaskManager.model.Task;
import com.TaskManager.TaskManager.model.TaskStatus;
import com.TaskManager.TaskManager.model.User;

import java.util.List;

public interface TaskService {

    List<Task> getAllTasksByUser(User user);

    Task getTaskByIdAndUser(Long id, User user);

    Task createTask(Task task, User user);

    Task updateTask(Long id, Task updatedTask, User user);

    void deleteTask(Long id, User user);

    List<Task> getTasksByStatus(User user, TaskStatus status);

    List<Task> searchTasksByTitle(User user, String keyword);
}
