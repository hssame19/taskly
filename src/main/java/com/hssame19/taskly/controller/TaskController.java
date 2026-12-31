package com.hssame19.taskly.controller;

import com.hssame19.taskly.domain.TaskStatus;
import com.hssame19.taskly.persistence.TaskEntity;
import com.hssame19.taskly.service.TaskService;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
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

    @GetMapping("/tasks")
    @ResponseStatus(HttpStatus.OK)
    PagedModel<TaskDTO> listTasks(
            @RequestParam(required = false) TaskStatus status,
            Pageable pageable
    ) throws BadRequestException {
        Page<TaskDTO> dtoPage = taskService.listTasks(status, pageable).map(task -> toDto(task));

        return new PagedModel<>(dtoPage);
    }
}