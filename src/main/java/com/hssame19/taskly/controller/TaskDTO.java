package com.hssame19.taskly.controller;

import com.hssame19.taskly.domain.TaskStatus;

import java.time.LocalDate;

public record TaskDTO(String id, String title, String description, LocalDate dueDate, TaskStatus status) {
}
