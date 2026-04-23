package com.example.ailog.module.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ailog.common.exception.BizException;
import com.example.ailog.common.result.ResultCode;
import com.example.ailog.module.file.dto.LogFilePageQueryDTO;
import com.example.ailog.module.file.entity.LogFile;
import com.example.ailog.module.file.mapper.LogFileMapper;
import com.example.ailog.module.file.service.LogFileService;
import com.example.ailog.module.file.utils.LogParseUtils;
import com.example.ailog.module.file.vo.LogFilePageVO;
import com.example.ailog.module.file.vo.LogFileUploadVO;
import com.example.ailog.module.file.vo.LogParseResultVO;
import com.example.ailog.module.record.entity.LogRecord;
import com.example.ailog.module.record.mapper.LogRecordMapper;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class LogFileServiceImpl implements LogFileService {

    private static final int BATCH_SIZE = 500;

    private final LogFileMapper logFileMapper;
    private final LogRecordMapper logRecordMapper;

    @Value("${app.log.upload-dir}")
    private String uploadDir;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LogFileUploadVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "上传文件不能为空");
        }
        try {
            Path directory = Path.of(uploadDir);
            Files.createDirectories(directory);
            String originalName = file.getOriginalFilename();
            String safeName = StringUtils.hasText(originalName) ? originalName : "unknown.log";
            String savedName = UUID.randomUUID() + "_" + safeName;
            Path targetPath = directory.resolve(savedName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            LogFile logFile = new LogFile();
            logFile.setFileName(safeName);
            logFile.setSourceType("APP_LOG");
            logFile.setFilePath(targetPath.toAbsolutePath().toString());
            logFile.setFileSize(file.getSize());
            logFile.setParseStatus("PENDING");
            logFile.setTotalLines(0);
            logFile.setParsedLines(0);
            logFileMapper.insert(logFile);
            return new LogFileUploadVO(logFile.getId(), logFile.getFileName(), logFile.getParseStatus());
        } catch (IOException e) {
            throw new BizException(ResultCode.SYSTEM_ERROR.getCode(), "文件保存失败: " + e.getMessage());
        }
    }

    @Override
    public LogFilePageVO pageQuery(LogFilePageQueryDTO queryDTO) {
        long pageNum = queryDTO.getPageNum() == null ? 1L : queryDTO.getPageNum();
        long pageSize = queryDTO.getPageSize() == null ? 10L : queryDTO.getPageSize();

        LambdaQueryWrapper<LogFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getFileName()), LogFile::getFileName, queryDTO.getFileName());
        wrapper.eq(StringUtils.hasText(queryDTO.getParseStatus()), LogFile::getParseStatus, queryDTO.getParseStatus());
        wrapper.orderByDesc(LogFile::getId);

        Page<LogFile> page = logFileMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<LogFilePageVO.LogFile> records = page.getRecords().stream()
                .map(item -> new LogFilePageVO.LogFile(
                        item.getId(),
                        item.getFileName(),
                        item.getSourceType(),
                        item.getFileSize(),
                        item.getParseStatus(),
                        item.getTotalLines(),
                        item.getParsedLines(),
                        item.getFilePath()))
                .collect(Collectors.toList());
        return new LogFilePageVO(page.getTotal(), pageNum, pageSize, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LogParseResultVO parse(Long id) {
        LogFile logFile = logFileMapper.selectById(id);
        if (logFile == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "日志文件不存在");
        }
        logFile.setParseStatus("PROCESSING");
        logFileMapper.updateById(logFile);

        try {
            List<String> lines = Files.readAllLines(Path.of(logFile.getFilePath()), StandardCharsets.UTF_8);
            int totalLines = lines.size();
            List<LogRecord> strictRecords = LogParseUtils.parseStrictRecords(lines);
            int strictParsedRecords = strictRecords.size();

            List<LogRecord> finalRecords = strictRecords;
            int fallbackParsedRecords = 0;
            if (strictParsedRecords == 0) {
                List<LogRecord> fallbackRecords = LogParseUtils.parseFallbackRecords(lines);
                fallbackParsedRecords = fallbackRecords.size();
                finalRecords = fallbackRecords;
            }
            int finalParsedRecords = finalRecords.size();
            log.info("parse-log-file id={}, totalLines={}, strictParsedRecords={}, fallbackParsedRecords={}, finalParsedRecords={}",
                    id, totalLines, strictParsedRecords, fallbackParsedRecords, finalParsedRecords);

            if (finalParsedRecords > 0) {
                saveParsedRecords(logFile, finalRecords);
            }
            String finalStatus = finalParsedRecords > 0 ? "SUCCESS" : "FAILED";

            logFile.setTotalLines(totalLines);
            logFile.setParsedLines(finalParsedRecords);
            logFile.setParseStatus(finalStatus);
            logFileMapper.updateById(logFile);
            return new LogParseResultVO(logFile.getId(), totalLines, finalParsedRecords, finalStatus);
        } catch (Exception e) {
            logFile.setParseStatus("FAILED");
            logFileMapper.updateById(logFile);
            throw new BizException(ResultCode.SYSTEM_ERROR.getCode(), "日志解析失败: " + e.getMessage());
        }
    }

    private void saveParsedRecords(LogFile file, List<LogRecord> records) {
        List<LogRecord> batch = new ArrayList<>(BATCH_SIZE);
        for (LogRecord record : records) {
            record.setFileId(file.getId());
            record.setSourceType(file.getSourceType());
            record.setCreateTime(LocalDateTime.now());
            batch.add(record);
            if (batch.size() >= BATCH_SIZE) {
                insertBatch(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            insertBatch(batch);
        }
    }

    private void insertBatch(List<LogRecord> batch) {
        for (LogRecord item : batch) {
            logRecordMapper.insert(item);
        }
    }
}
