package com.example.ailog.module.record.service;

import com.example.ailog.module.record.vo.ExceptionTopVO;
import com.example.ailog.module.record.vo.LogLevelStatVO;
import com.example.ailog.module.record.vo.LogSummaryVO;

import java.util.List;

public interface LogStatService {
    List<LogLevelStatVO> levelStats(Long fileId);

    List<ExceptionTopVO> exceptionTop(Long fileId, Integer topN);

    LogSummaryVO summary(Long fileId);
}
