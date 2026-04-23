package com.example.ailog.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AiAnalysisSubmitVO {
    private Long taskId;
    private String taskNo;
    private String status;
}
