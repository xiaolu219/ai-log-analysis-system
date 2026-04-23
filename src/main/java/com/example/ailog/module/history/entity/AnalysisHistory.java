package com.example.ailog.module.history.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("analysis_history")
public class AnalysisHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String taskName;
    private LocalDateTime createdTime;
}
