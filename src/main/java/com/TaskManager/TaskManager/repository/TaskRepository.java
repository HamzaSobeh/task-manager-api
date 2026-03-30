package com.TaskManager.TaskManager.repository;

import com.TaskManager.TaskManager.model.Task;
import com.TaskManager.TaskManager.model.TaskStatus;
import com.TaskManager.TaskManager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>{

    // This returns all tasks for the logged-in user only.
    List<Task> findByUser(User user);

    // Finds task by id, then manually checks if task belongs to user.
    Optional<Task> findByIdAndUser(Long id, User user);

    // Returns only the user's tasks with a certain status.
    List<Task> findByUserAndStatus(User user, TaskStatus status);

    // Searches task titles for logged-in user only, and ignores uppercase/lowercase differences.
    List<Task> findByUserAndTitleContainingIgnoreCase(User user, String title);
}
