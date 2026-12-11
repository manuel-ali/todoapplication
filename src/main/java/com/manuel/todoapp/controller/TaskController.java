package com.manuel.todoapp.controller;

import com.manuel.todoapp.dto.TaskRequest;
import com.manuel.todoapp.dto.TaskResponse;
import com.manuel.todoapp.model.TaskPriority;
import com.manuel.todoapp.model.TaskStatus;
import com.manuel.todoapp.model.User;
import com.manuel.todoapp.service.TaskService;
import com.manuel.todoapp.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TaskRequest taskRequest) {
        User user = getUserByUserDetails(userDetails);

        TaskResponse response = taskService.createTask(user, taskRequest);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public Page<TaskResponse> getUserTasks(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) TaskStatus status, @RequestParam(required = false) TaskPriority priority,
            Pageable pageable) {
        User user = getUserByUserDetails(userDetails);

        return taskService.getTasksByUser(user.getId(), status, priority, pageable);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = getUserByUserDetails(userDetails);

        return taskService.getTaskById(user, id);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTaskById(@AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TaskRequest taskRequest, @PathVariable Long id) {
        User user = getUserByUserDetails(userDetails);

        return taskService.updateTask(user, taskRequest, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTaskById(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long id) {
        User user = getUserByUserDetails(userDetails);

        taskService.deleteTask(user, id);
    }

    private User getUserByUserDetails(UserDetails userDetails) {
        String username = userDetails.getUsername();

        return userService.findUserByEmail(username);
    }
}
