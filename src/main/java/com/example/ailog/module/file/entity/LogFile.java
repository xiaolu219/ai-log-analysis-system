package com.example.ailog.module.file.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_log_file")
public class LogFile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String fileName;
    private String sourceType;
    private String filePath;
    private Long fileSize;
    private String parseStatus;
    private Integer totalLines;
    private Integer parsedLines;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
