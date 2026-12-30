package com.hssame19.taskly.persistence;

import com.hssame19.taskly.domain.TaskStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "tb_tasks")
public class TaskEntity {
    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Instant createdAt; // maps to "created_at"

    @Column
    private String description;

    @Column
    private LocalDate dueDate; // maps to "due_date"

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    public TaskEntity(String id, String title, String description, LocalDate dueDate, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.createdAt = Instant.now();
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
    }

    protected TaskEntity() {

    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public String getDescription() {
        return this.description;
    }

    public LocalDate getDueDate() {
        return this.dueDate;
    }

    public TaskStatus getStatus() {
        return this.status;
    }
}
