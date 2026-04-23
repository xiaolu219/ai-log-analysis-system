package com.example.ailog.module.file.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LogFileUploadVO {
    private Long id;
    private String fileName;
    private String parseStatus;
}
