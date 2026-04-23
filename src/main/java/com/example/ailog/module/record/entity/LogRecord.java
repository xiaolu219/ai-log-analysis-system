package com.example.ailog.module.record.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_log_record")
public class LogRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fileId;
    private String sourceType;
    private String threadName;
    private String loggerName;
    private String traceId;
    private String exceptionType;
    private String logLevel;
    private String content;
    private String stackTrace;
    private LocalDateTime logTime;
    private LocalDateTime createTime;
}
