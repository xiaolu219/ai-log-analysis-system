package com.example.ailog.module.history.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnalysisHistoryVO {
    private Long id;
    private Long taskId;
    private String taskName;
    private LocalDateTime createdTime;
}
