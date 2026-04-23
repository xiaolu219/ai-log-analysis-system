package com.example.ailog.module.ai.controller;

import com.example.ailog.common.result.Result;
import com.example.ailog.module.ai.dto.AiAnalysisRequestDTO;
import com.example.ailog.module.ai.service.AiAnalysisService;
import com.example.ailog.module.ai.vo.AiAnalysisResponseVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI日志分析控制器
 * <p>
 * 提供基于AI的日志智能分析功能，支持自然语言查询和智能分析
 * </p>
 *
 * @author AI Log Analysis System
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ai")
public class AiAnalysisController {

    private final AiAnalysisService aiAnalysisService;

    /**
     * AI智能分析日志
     *
     * @param requestDTO 分析请求，包含文件ID和分析问题
     * @return AI分析结果
     */
    @PostMapping("/analyze")
    public Result<AiAnalysisResponseVO> analyze(@RequestBody @Valid AiAnalysisRequestDTO requestDTO) {
        return Result.success(aiAnalysisService.analyze(requestDTO));
    }
}
