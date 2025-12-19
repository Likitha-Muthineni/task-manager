package com.taskmanager.dto;

import com.taskmanager.entity.Task.Priority;
import com.taskmanager.entity.Task.Status;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Priority priority;
    private Status status;
    private String category;
    private String reminder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}