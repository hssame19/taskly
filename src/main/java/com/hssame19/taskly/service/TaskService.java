package com.hssame19.taskly.service;

import com.hssame19.taskly.domain.TaskStatus;
import com.hssame19.taskly.persistence.TaskEntity;
import com.hssame19.taskly.persistence.TaskRepository;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskEntity createTask(String title, String description, LocalDate dueDate, TaskStatus status) {
        String id = UUID.randomUUID().toString();

        if(status == null) {
            status = TaskStatus.TODO;
        }

        return taskRepository.save(new TaskEntity(id, title, description, dueDate, status));
    }

    public TaskEntity getTask(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found."));
    }

    public Page<TaskEntity> listTasks(TaskStatus status, Pageable pageable) throws BadRequestException {
        if(pageable.getPageNumber() < 0 && pageable.getPageSize() == 0) {
            throw new BadRequestException();
        }

        if(pageable.getPageSize() > 100) {
            pageable = PageRequest.of(pageable.getPageNumber(), 50);
        }

        if(status == null) {
            return taskRepository.findAllByOrderByCreatedAtDesc(pageable);
        } else {
            return taskRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        }
    }
}
