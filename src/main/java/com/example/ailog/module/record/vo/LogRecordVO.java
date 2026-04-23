package com.example.ailog.module.record.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LogRecordVO {
    private Long id;
    private String logLevel;
    private String content;
    private LocalDateTime logTime;
}
