package com.example.ailog.module.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiAnalysisRequestDTO {
    private Long fileId;
    private String question;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
