package com.interviewer.judge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.judge.config.JudgeProperties;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Low-level HTTP client for Judge0 CE ({@code /submissions?base64_encoded=true&wait=true}).
 */
@Component
public class Judge0Client {

    private static final Logger log = LoggerFactory.getLogger(Judge0Client.class);

    private static final Map<String, Integer> LANGUAGE_IDS = Map.of(
            "cpp", 54,
            "c++", 54,
            "java", 62,
            "python", 71,
            "py", 71,
            "javascript", 63,
            "js", 63);

    private final JudgeProperties props;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public Judge0Client(JudgeProperties props, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.props = props;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(props.getBaseUrl()).build();
    }

    public int resolveLanguageId(String language) {
        String key = language == null ? "" : language.toLowerCase(Locale.ROOT).trim();
        Integer id = LANGUAGE_IDS.get(key);
        if (id == null) {
            throw new BadRequestException(
                    ErrorCode.VALIDATION_ERROR,
                    "Unsupported language '" + language + "'. Supported: java, python, cpp, javascript");
        }
        return id;
    }

    public JudgeExecutionResult execute(int languageId, String sourceCode, String stdin, String expectedOutput) {
        Map<String, Object> body = new HashMap<>();
        body.put("language_id", languageId);
        body.put("source_code", encodeBase64(sourceCode));
        body.put("stdin", encodeBase64(stdin == null ? "" : stdin));
        body.put("cpu_time_limit", props.getCpuTimeLimit());
        body.put("memory_limit", props.getMemoryLimitKb());

        if (expectedOutput != null) {
            body.put("expected_output", encodeBase64(expectedOutput));
        }

        try {
            RestClient.RequestBodySpec req = restClient.post()
                    .uri("/submissions?base64_encoded=true&wait=true")
                    .contentType(MediaType.APPLICATION_JSON);

            if (props.getApiKey() != null && !props.getApiKey().isBlank()) {
                req.header("X-Auth-Token", props.getApiKey());
            }

            String raw = req.body(body).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(raw);

            int statusId = root.path("status").path("id").asInt(0);
            String statusDesc = root.path("status").path("description").asText("Unknown");
            String stdout = decodeBase64(root.path("stdout").asText(null));
            String stderr = decodeBase64(root.path("stderr").asText(null));
            String compileOutput = decodeBase64(root.path("compile_output").asText(null));

            Integer runtimeMs = parseTimeMs(root.path("time").asText(null));
            Integer memoryKb = root.path("memory").isNumber() ? root.path("memory").asInt() : null;

            boolean passed;
            if (expectedOutput != null) {
                passed = statusId == 3 && normalizeOut(stdout).equals(normalizeOut(expectedOutput));
                if (statusId == 3 && !passed) {
                    statusDesc = "Wrong Answer";
                }
            } else {
                passed = statusId == 3;
            }

            return new JudgeExecutionResult(passed, statusDesc, stdout, stderr, compileOutput, runtimeMs, memoryKb);
        } catch (ResourceAccessException ex) {
            log.warn("Judge0 unreachable at {}: {}", props.getBaseUrl(), ex.getMessage());
            throw new BadRequestException(
                    ErrorCode.INTERNAL_ERROR,
                    "Code sandbox (Judge0) is currently offline at " + props.getBaseUrl());
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Judge0 execution failed", ex);
            throw new BadRequestException(ErrorCode.INTERNAL_ERROR, "Code execution failed: " + ex.getMessage());
        }
    }

    private String encodeBase64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decodeBase64(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String cleaned = value.replaceAll("\\s+", "");
        byte[] decoded = Base64.getDecoder().decode(cleaned);
        return new String(decoded, StandardCharsets.UTF_8);
    }

    private Integer parseTimeMs(String timeSec) {
        if (timeSec == null || timeSec.isBlank()) {
            return null;
        }
        try {
            return (int) Math.round(Double.parseDouble(timeSec) * 1000.0);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String normalizeOut(String s) {
        return s == null ? "" : s.replace("\r\n", "\n").trim();
    }

    public record JudgeExecutionResult(
            boolean passed,
            String status,
            String stdout,
            String stderr,
            String compileOutput,
            Integer runtimeMs,
            Integer memoryKb) {
    }
}
