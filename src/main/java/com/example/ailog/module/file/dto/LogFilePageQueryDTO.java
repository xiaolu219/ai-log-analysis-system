package com.example.ailog.module.file.dto;

import lombok.Data;

@Data
public class LogFilePageQueryDTO {
    private String fileName;
    private String parseStatus;
    private Long pageNum = 1L;
    private Long pageSize = 10L;
}
