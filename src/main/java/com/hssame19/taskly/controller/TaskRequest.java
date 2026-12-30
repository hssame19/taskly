package com.hssame19.taskly.controller;

import com.hssame19.taskly.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record TaskRequest(@NotBlank String title, String description, LocalDate dueDate, TaskStatus status) {
}
