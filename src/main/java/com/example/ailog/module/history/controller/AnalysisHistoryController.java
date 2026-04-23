package com.example.ailog.module.history.controller;

import com.example.ailog.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analysis-history")
public class AnalysisHistoryController {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("analysis history module ready");
    }
}
