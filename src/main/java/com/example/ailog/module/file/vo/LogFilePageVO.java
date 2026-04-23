package com.example.ailog.module.file.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LogFilePageVO {
    private Long total;
    private Long pageNum;
    private Long pageSize;
    private List<LogFile> records;

    @Data
    @AllArgsConstructor
    public static class LogFile {
        private Long id;
        private String fileName;
        private String sourceType;
        private Long fileSize;
        private String parseStatus;
        private Integer totalLines;
        private Integer parsedLines;
        private String filePath;
    }
}
