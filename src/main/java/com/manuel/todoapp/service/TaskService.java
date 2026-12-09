package com.manuel.todoapp.service;

import com.manuel.todoapp.dto.TaskRequest;
import com.manuel.todoapp.dto.TaskResponse;
import com.manuel.todoapp.exception.InvalidSortPropertyException;
import com.manuel.todoapp.exception.ResourceNotFoundException;
import com.manuel.todoapp.mapper.TaskMapper;
import com.manuel.todoapp.model.Task;
import com.manuel.todoapp.model.TaskPriority;
import com.manuel.todoapp.model.TaskStatus;
import com.manuel.todoapp.model.User;
import com.manuel.todoapp.repository.TaskRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of("id", "title", "status", "priority", "dueDate", "createdAt");
    
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidSortPropertyException(order.getProperty());
            }
        }
    }

    public List<TaskResponse> getAllTasks() {
        List<Task> taskList = taskRepository.findAll();
        return taskMapper.toDtoFromEntity(taskList);
    }

    public Page<TaskResponse> getTasksByUser(Long userId, TaskStatus status, TaskPriority priority, Pageable pageable) {
        validateSort(pageable);

        Page<Task> taskPage = taskRepository.findUserTasks(userId, status, priority, pageable);

        return taskPage.map(taskMapper::toDtoFromEntity);
    }

    public TaskResponse getTaskById(User user, Long id) {
        Task task = findTaskById(id);

        validateOwnership(user, task);

        return taskMapper.toDtoFromEntity(task);
    }

    public TaskResponse createTask(User user, TaskRequest taskRequest) {
        Task task = taskMapper.toEntityFromDto(user, taskRequest);
        task = taskRepository.save(task);

        return taskMapper.toDtoFromEntity(task);
    }

    public TaskResponse updateTask(User user, TaskRequest request, Long id) {
        Task taskToUpdate = findTaskById(id);

        validateOwnership(user, taskToUpdate);

        taskMapper.updateEntityFromDto(taskToUpdate, request);

        Task task = taskRepository.save(taskToUpdate);

        return taskMapper.toDtoFromEntity(task);
    }

    public void deleteTask(User user, Long id) {
        Task taskToDelete = findTaskById(id);

        validateOwnership(user, taskToDelete);

        taskRepository.deleteById(id);
    }

    public Task findTaskById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    public void validateOwnership(User user, Task task) {
        if (!task.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Task not found");
        }
    }
}
