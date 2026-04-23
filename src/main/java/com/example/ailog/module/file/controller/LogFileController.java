package com.example.ailog.module.file.controller;

import com.example.ailog.common.result.Result;
import com.example.ailog.module.file.dto.LogFilePageQueryDTO;
import com.example.ailog.module.file.service.LogFileService;
import com.example.ailog.module.file.vo.LogFilePageVO;
import com.example.ailog.module.file.vo.LogFileUploadVO;
import com.example.ailog.module.file.vo.LogParseResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 日志文件管理控制器
 * <p>
 * 提供日志文件的上传、分页查询和解析功能
 * </p>
 *
 * @author AI Log Analysis System
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/log-files")
public class LogFileController {

    private final LogFileService logFileService;

    /**
     * 上传日志文件
     *
     * @param file 上传的日志文件
     * @return 上传结果，包含文件ID和基本信息
     */
    @PostMapping("/upload")
    public Result<LogFileUploadVO> upload(MultipartFile file) {
        return Result.success(logFileService.upload(file));
    }

    /**
     * 分页查询日志文件列表
     *
     * @param queryDTO 查询条件，包含分页参数和过滤条件
     * @return 分页查询结果
     */
    @GetMapping("/page")
    public Result<LogFilePageVO> page(LogFilePageQueryDTO queryDTO) {
        return Result.success(logFileService.pageQuery(queryDTO));
    }

    /**
     * 解析日志文件
     *
     * @param id 日志文件ID
     * @return 解析结果，包含解析状态和统计信息
     */
    @PostMapping("/{id}/parse")
    public Result<LogParseResultVO> parse(@PathVariable Long id) {
        return Result.success(logFileService.parse(id));
    }
}
