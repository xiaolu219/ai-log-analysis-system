package com.example.ailog.module.record.controller;

import com.example.ailog.common.result.Result;
import com.example.ailog.module.record.service.LogStatService;
import com.example.ailog.module.record.vo.ExceptionTopVO;
import com.example.ailog.module.record.vo.LogLevelStatVO;
import com.example.ailog.module.record.vo.LogSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 日志统计分析控制器
 * <p>
 * 提供日志数据的统计分析功能，包括日志级别统计、异常排行和汇总信息
 * </p>
 *
 * @author AI Log Analysis System
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/log-stats")
public class LogStatController {

    private final LogStatService logStatService;

    /**
     * 获取日志级别统计
     *
     * @param fileId 日志文件ID
     * @return 各日志级别的数量统计
     */
    @GetMapping("/levels")
    public Result<List<LogLevelStatVO>> levels(@RequestParam Long fileId) {
        return Result.success(logStatService.levelStats(fileId));
    }

    /**
     * 获取异常排行
     *
     * @param fileId 日志文件ID
     * @param topN 返回的异常数量（可选，默认返回前10）
     * @return 异常出现次数排行
     */
    @GetMapping("/exceptions/top")
    public Result<List<ExceptionTopVO>> exceptionTop(@RequestParam Long fileId,
                                                     @RequestParam(required = false) Integer topN) {
        return Result.success(logStatService.exceptionTop(fileId, topN));
    }

    /**
     * 获取日志汇总信息
     *
     * @param fileId 日志文件ID
     * @return 日志文件的总览信息，包括总记录数、时间范围等
     */
    @GetMapping("/summary")
    public Result<LogSummaryVO> summary(@RequestParam Long fileId) {
        return Result.success(logStatService.summary(fileId));
    }
}
