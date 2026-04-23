package com.example.ailog.module.record.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ailog.common.exception.BizException;
import com.example.ailog.common.result.ResultCode;
import com.example.ailog.module.record.dto.LogRecordQueryDTO;
import com.example.ailog.module.record.entity.LogRecord;
import com.example.ailog.module.record.mapper.LogRecordMapper;
import com.example.ailog.module.record.service.LogRecordService;
import com.example.ailog.module.record.vo.LogRecordDetailVO;
import com.example.ailog.module.record.vo.LogRecordPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogRecordServiceImpl implements LogRecordService {

    private final LogRecordMapper logRecordMapper;

    @Override
    public LogRecordPageVO query(LogRecordQueryDTO queryDTO) {
        long pageNum = normalizePageNum(queryDTO.getPageNum());
        long pageSize = normalizePageSize(queryDTO.getPageSize());
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getFileId() != null, LogRecord::getFileId, queryDTO.getFileId());
        wrapper.eq(StringUtils.hasText(queryDTO.getLogLevel()), LogRecord::getLogLevel, queryDTO.getLogLevel());
        wrapper.like(StringUtils.hasText(queryDTO.getKeyword()), LogRecord::getContent, queryDTO.getKeyword());
        wrapper.eq(StringUtils.hasText(queryDTO.getExceptionType()), LogRecord::getExceptionType, queryDTO.getExceptionType());
        wrapper.ge(queryDTO.getStartTime() != null, LogRecord::getLogTime, queryDTO.getStartTime());
        wrapper.le(queryDTO.getEndTime() != null, LogRecord::getLogTime, queryDTO.getEndTime());
        wrapper.orderByDesc(LogRecord::getId);

        Page<LogRecord> page = logRecordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<LogRecordPageVO.RecordItem> records = page.getRecords().stream()
                .map(item -> new LogRecordPageVO.RecordItem(
                        item.getId(),
                        item.getFileId(),
                        item.getLogTime(),
                        item.getLogLevel(),
                        item.getTraceId(),
                        item.getExceptionType(),
                        item.getContent()
                ))
                .collect(Collectors.toList());
        return new LogRecordPageVO(page.getTotal(), pageNum, pageSize, records);
    }

    @Override
    public LogRecordDetailVO detail(Long id) {
        LogRecord record = logRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "日志记录不存在");
        }
        LogRecordDetailVO detail = new LogRecordDetailVO();
        detail.setId(record.getId());
        detail.setFileId(record.getFileId());
        detail.setLogTime(record.getLogTime());
        detail.setLogLevel(record.getLogLevel());
        detail.setTraceId(record.getTraceId());
        detail.setExceptionType(record.getExceptionType());
        detail.setContent(record.getContent());
        detail.setStackTrace(record.getStackTrace());
        detail.setLoggerName(record.getLoggerName());
        detail.setThreadName(record.getThreadName());
        detail.setSourceType(record.getSourceType());
        detail.setCreateTime(record.getCreateTime());
        return detail;
    }

    private long normalizePageNum(Long pageNum) {
        if (pageNum == null || pageNum <= 0) {
            return 1L;
        }
        return pageNum;
    }

    private long normalizePageSize(Long pageSize) {
        if (pageSize == null || pageSize <= 0) {
            return 10L;
        }
        return Math.min(pageSize, 100L);
    }
}
