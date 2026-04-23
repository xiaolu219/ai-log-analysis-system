package com.example.ailog.module.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SimpleAiClient {

    @Value("${app.ai.enabled:true}")
    private boolean enabled;

    @Value("${app.ai.base-url:https://api.deepseek.com/chat/completions}")
    private String baseUrl;

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:deepseek-chat}")
    private String model;

    @Value("${app.ai.temperature:0.2}")
    private double temperature;

    @Value("${app.ai.connect-timeout-ms:10000}")
    private int connectTimeoutMs;

    @Value("${app.ai.read-timeout-ms:30000}")
    private int readTimeoutMs;

    private final ObjectMapper objectMapper;

    /**
     * 调用大模型分析 prompt。
     * 返回值约定：
     * 1. 成功时返回模型 message.content 文本
     * 2. 失败/未配置 key/未启用时返回空字符串，由上层走本地兜底分析
     */
    public String analyze(String prompt) {
        if (!enabled) {
            log.warn("AI is disabled by config, fallback to local analysis.");
            return "";
        }

        if (!StringUtils.hasText(apiKey)) {
            log.warn("AI apiKey is empty, fallback to local analysis.");
            return "";
        }

        if (!StringUtils.hasText(prompt)) {
            log.warn("AI prompt is empty, fallback to local analysis.");
            return "";
        }

        log.info("Calling AI model, baseUrl={}, model={}, apiKeyPresent={}",
                baseUrl, model, (apiKey != null && !apiKey.isBlank()));

        try {
            RestTemplate restTemplate = buildRestTemplate();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(new MediaType("application", "json", StandardCharsets.UTF_8));
            headers.setBearerAuth(apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", temperature);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", "你是日志分析助手。请严格输出JSON，不要markdown，不要代码块。"),
                    Map.of("role", "user", "content", prompt)
            ));

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Call AI model failed, httpStatus={}", response.getStatusCode());
                return "";
            }

            String responseBody = response.getBody();
            if (!StringUtils.hasText(responseBody)) {
                log.error("Call AI model failed, empty response body.");
                return "";
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");

            if (contentNode.isMissingNode() || !StringUtils.hasText(contentNode.asText())) {
                log.error("Call AI model failed, content not found in response.");
                return "";
            }

            log.info("AI model call finished successfully, responseLength={}",
                    contentNode.asText("").length());

            return contentNode.asText();
        } catch (Exception ex) {
            log.error("Call AI model failed, fallback to local analysis: {}", ex.getMessage(), ex);
            return "";
        }
    }

    private RestTemplate buildRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }
}