package com.example.ailog.module.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ailog.common.exception.BizException;
import com.example.ailog.common.result.ResultCode;
import com.example.ailog.module.ai.client.SimpleAiClient;
import com.example.ailog.module.ai.dto.AiAnalysisRequestDTO;
import com.example.ailog.module.ai.service.AiAnalysisService;
import com.example.ailog.module.ai.vo.AiAnalysisResponseVO;
import com.example.ailog.module.record.entity.LogRecord;
import com.example.ailog.module.record.mapper.LogRecordMapper;
import com.example.ailog.module.record.vo.LogSummaryVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private static final int CONTEXT_LIMIT = 30;

    private final LogRecordMapper logRecordMapper;
    private final SimpleAiClient simpleAiClient;
    private final ObjectMapper objectMapper;

    @Override
    public AiAnalysisResponseVO analyze(AiAnalysisRequestDTO requestDTO) {
        validateRequest(requestDTO);

        List<LogRecord> records = loadContextLogs(requestDTO);
        LogSummaryVO summary = normalizeSummary(logRecordMapper.selectSummaryByFileId(requestDTO.getFileId()));
        String prompt = buildPrompt(requestDTO, summary, records);
        String modelResult = simpleAiClient.analyze(prompt);

        return parseOrFallback(modelResult, requestDTO, summary, records);
    }

    private void validateRequest(AiAnalysisRequestDTO requestDTO) {
        if (requestDTO.getFileId() == null || requestDTO.getFileId() <= 0) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "文件ID不能为空");
        }
        if (!StringUtils.hasText(requestDTO.getQuestion())) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "分析问题不能为空");
        }
    }

    private List<LogRecord> loadContextLogs(AiAnalysisRequestDTO requestDTO) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogRecord::getFileId, requestDTO.getFileId());
        wrapper.ge(requestDTO.getStartTime() != null, LogRecord::getLogTime, requestDTO.getStartTime());
        wrapper.le(requestDTO.getEndTime() != null, LogRecord::getLogTime, requestDTO.getEndTime());
        wrapper.orderByDesc(LogRecord::getId);
        Page<LogRecord> page = logRecordMapper.selectPage(new Page<>(1, CONTEXT_LIMIT), wrapper);
        return page.getRecords();
    }

    private String buildPrompt(AiAnalysisRequestDTO requestDTO, LogSummaryVO summary, List<LogRecord> records) {
        String logContext = records.stream()
                .map(item -> String.format("[%s][%s] %s",
                        item.getLogTime(),
                        item.getLogLevel(),
                        item.getContent()))
                .collect(Collectors.joining("\n"));

        return """
                请基于以下日志信息回答问题，并严格返回JSON，字段为：
                summary, reasonAnalysis, suggestion, evidence, confidence
                其中confidence为0~1之间的小数。

                用户问题：
                %s

                日志汇总：
                total=%d, info=%d, warn=%d, error=%d

                日志样本（最近%d条）：
                %s
                """.formatted(
                requestDTO.getQuestion(),
                summary.getTotalCount(),
                summary.getInfoCount(),
                summary.getWarnCount(),
                summary.getErrorCount(),
                records.size(),
                logContext
        );
    }

    private AiAnalysisResponseVO parseOrFallback(String modelResult,
                                                 AiAnalysisRequestDTO requestDTO,
                                                 LogSummaryVO summary,
                                                 List<LogRecord> records) {
        if (StringUtils.hasText(modelResult)) {
            try {
                JsonNode root = objectMapper.readTree(modelResult);
                AiAnalysisResponseVO vo = new AiAnalysisResponseVO();
                vo.setSummary(root.path("summary").asText(""));
                vo.setReasonAnalysis(root.path("reasonAnalysis").asText(""));
                vo.setSuggestion(root.path("suggestion").asText(""));
                vo.setEvidence(root.path("evidence").asText(""));
                vo.setConfidence(root.path("confidence").asDouble(0.75));
                if (StringUtils.hasText(vo.getSummary())) {
                    return vo;
                }
            } catch (Exception ignored) {
                // 模型返回非JSON时回退到本地规则分析
            }
        }

        String firstEvidence = records.isEmpty() ? "当前时间范围内未查询到日志内容"
                : records.stream().limit(3).map(LogRecord::getContent).collect(Collectors.joining(" | "));
        String reason = summary.getErrorCount() > 0
                ? "日志中存在ERROR级别信息，疑似有异常链路。"
                : (summary.getWarnCount() > 0 ? "日志中存在WARN级别信息，建议重点关注潜在风险。" : "未发现明显异常级别日志。");
        String suggestion = summary.getErrorCount() > 0
                ? "建议先按异常类型与traceId进行聚类排查，并回放最近错误请求。"
                : "建议持续观察并补充关键业务埋点，提高问题定位精度。";

        return new AiAnalysisResponseVO(
                "针对问题「" + requestDTO.getQuestion() + "」完成了基于日志样本的初步分析。",
                reason,
                suggestion,
                firstEvidence,
                0.68
        );
    }

    private LogSummaryVO normalizeSummary(LogSummaryVO summary) {
        LogSummaryVO result = summary == null ? new LogSummaryVO() : summary;
        if (result.getTotalCount() == null) {
            result.setTotalCount(0L);
        }
        if (result.getInfoCount() == null) {
            result.setInfoCount(0L);
        }
        if (result.getWarnCount() == null) {
            result.setWarnCount(0L);
        }
        if (result.getErrorCount() == null) {
            result.setErrorCount(0L);
        }
        return result;
    }
}
