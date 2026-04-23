package com.example.ailog.module.file.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LogParseResultVO {
    private Long fileId;
    private Integer totalLines;
    private Integer parsedLines;
    private String parseStatus;
}
