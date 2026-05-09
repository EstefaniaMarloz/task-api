package com.estefania.taskapi.dto.response;

import com.estefania.taskapi.enums.TaskPriority;
import com.estefania.taskapi.enums.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dueDate,

        String owner,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime updatedAt
) {}
