package com.example.ailog.module.ai.service;

import com.example.ailog.module.ai.dto.AiAnalysisRequestDTO;
import com.example.ailog.module.ai.vo.AiAnalysisResponseVO;

public interface AiAnalysisService {
    AiAnalysisResponseVO analyze(AiAnalysisRequestDTO requestDTO);
}
