package com.example.ailog.module.record.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogRecordDetailVO {
    private Long id;
    private Long fileId;
    private LocalDateTime logTime;
    private String logLevel;
    private String traceId;
    private String exceptionType;
    private String content;

    private String stackTrace;
    private String loggerName;
    private String threadName;
    private String sourceType;
    private LocalDateTime createTime;
}
