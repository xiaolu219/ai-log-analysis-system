package com.example.ailog.module.record.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class LogRecordPageVO {
    private Long total;
    private Long pageNum;
    private Long pageSize;
    private List<RecordItem> records;

    @Data
    @AllArgsConstructor
    public static class RecordItem {
        private Long id;
        private Long fileId;
        private LocalDateTime logTime;
        private String logLevel;
        private String traceId;
        private String exceptionType;
        private String content;
    }
}
