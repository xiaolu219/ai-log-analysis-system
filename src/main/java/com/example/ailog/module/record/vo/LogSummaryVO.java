package com.example.ailog.module.record.vo;

import lombok.Data;

@Data
public class LogSummaryVO {
    private Long totalCount;
    private Long infoCount;
    private Long warnCount;
    private Long errorCount;
}
