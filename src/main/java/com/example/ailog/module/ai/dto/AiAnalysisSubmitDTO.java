package com.example.ailog.module.ai.dto;

import lombok.Data;

@Data
public class AiAnalysisSubmitDTO {
    private String taskName;
    private String analysisType;
    private Long fileId;
}
