package com.example.ailog.module.record.controller;

import com.example.ailog.common.result.Result;
import com.example.ailog.module.record.dto.LogRecordQueryDTO;
import com.example.ailog.module.record.service.LogRecordService;
import com.example.ailog.module.record.vo.LogRecordDetailVO;
import com.example.ailog.module.record.vo.LogRecordPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 日志记录管理控制器
 * <p>
 * 提供日志记录的查询和详情查看功能
 * </p>
 *
 * @author AI Log Analysis System
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/log-records")
public class LogRecordController {

    private final LogRecordService logRecordService;

    /**
     * 查询日志记录列表
     *
     * @param queryDTO 查询条件，包含文件ID、日志级别、时间范围等过滤条件
     * @return 分页查询结果
     */
    @PostMapping("/query")
    public Result<LogRecordPageVO> query(@RequestBody LogRecordQueryDTO queryDTO) {
        return Result.success(logRecordService.query(queryDTO));
    }

    /**
     * 查看日志记录详情
     *
     * @param id 日志记录ID
     * @return 日志记录详细信息
     */
    @GetMapping("/{id}")
    public Result<LogRecordDetailVO> detail(@PathVariable Long id) {
        return Result.success(logRecordService.detail(id));
    }
}
