package com.example.ailog.module.record.service.impl;

import com.example.ailog.common.exception.BizException;
import com.example.ailog.common.result.ResultCode;
import com.example.ailog.module.record.mapper.LogRecordMapper;
import com.example.ailog.module.record.service.LogStatService;
import com.example.ailog.module.record.vo.ExceptionTopVO;
import com.example.ailog.module.record.vo.LogLevelStatVO;
import com.example.ailog.module.record.vo.LogSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LogStatServiceImpl implements LogStatService {

    private static final int DEFAULT_TOP_N = 10;
    private static final int MAX_TOP_N = 100;

    private final LogRecordMapper logRecordMapper;

    @Override
    public List<LogLevelStatVO> levelStats(Long fileId) {
        validateFileId(fileId);
        return logRecordMapper.selectLevelStatsByFileId(fileId);
    }

    @Override
    public List<ExceptionTopVO> exceptionTop(Long fileId, Integer topN) {
        validateFileId(fileId);
        int finalTopN = normalizeTopN(topN);
        return logRecordMapper.selectExceptionTopByFileId(fileId, finalTopN);
    }

    @Override
    public LogSummaryVO summary(Long fileId) {
        validateFileId(fileId);
        LogSummaryVO summary = logRecordMapper.selectSummaryByFileId(fileId);
        if (summary == null) {
            summary = new LogSummaryVO();
            summary.setTotalCount(0L);
            summary.setInfoCount(0L);
            summary.setWarnCount(0L);
            summary.setErrorCount(0L);
            return summary;
        }
        if (summary.getTotalCount() == null) {
            summary.setTotalCount(0L);
        }
        if (summary.getInfoCount() == null) {
            summary.setInfoCount(0L);
        }
        if (summary.getWarnCount() == null) {
            summary.setWarnCount(0L);
        }
        if (summary.getErrorCount() == null) {
            summary.setErrorCount(0L);
        }
        return summary;
    }

    private void validateFileId(Long fileId) {
        if (fileId == null || fileId <= 0) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "文件ID不能为空");
        }
    }

    private int normalizeTopN(Integer topN) {
        if (topN == null || topN <= 0) {
            return DEFAULT_TOP_N;
        }
        return Math.min(topN, MAX_TOP_N);
    }
}
