package com.example.ailog.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAnalysisResponseVO {
    private String summary;
    private String reasonAnalysis;
    private String suggestion;
    private String evidence;
    private Double confidence;
}
