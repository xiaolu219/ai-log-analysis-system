package com.example.ailog.module.history.dto;

import lombok.Data;

@Data
public class AnalysisHistoryPageQueryDTO {
    private String taskName;
    private Long pageNum = 1L;
    private Long pageSize = 10L;
}
