package com.example.ailog.module.record.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogRecordQueryDTO {
    private Long fileId;
    private Long pageNum = 1L;
    private Long pageSize = 10L;

    private String logLevel;
    private String keyword;
    private String exceptionType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
