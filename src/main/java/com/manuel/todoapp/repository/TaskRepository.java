package com.manuel.todoapp.repository;

import com.manuel.todoapp.model.Task;
import com.manuel.todoapp.model.TaskPriority;
import com.manuel.todoapp.model.TaskStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND (:status IS NULL OR t.status = :status) AND (:priority IS NULL OR t.priority = :priority)")
    Page<Task> findUserTasks(@Param("userId") Long userId, @Param("status") TaskStatus status, @Param("priority") TaskPriority priority,
        Pageable pageable);
}