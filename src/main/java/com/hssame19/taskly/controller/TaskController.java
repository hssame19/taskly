package com.hssame19.taskly.controller;

import com.hssame19.taskly.persistence.TaskEntity;
import com.hssame19.taskly.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    TaskDTO toDto(TaskEntity task) {
        return new TaskDTO(task.getId(), task.getTitle(), task.getDescription(), task.getDueDate(), task.getStatus());
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDTO createTask (@RequestBody @Valid TaskRequest request) {
        TaskEntity task = taskService.createTask(request.title(), request.description(), request.dueDate(), request.status());
        return toDto(task);
    }

    @GetMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.OK)
    public TaskDTO getTask(@PathVariable String id) {
        TaskEntity task = taskService.getTask(id);
        return toDto(task);
    }
}