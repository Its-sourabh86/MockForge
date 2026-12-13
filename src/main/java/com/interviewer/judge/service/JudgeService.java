package com.interviewer.judge.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.judge.dto.RunTestsRequest;
import com.interviewer.judge.dto.RunTestsResponse;
import com.interviewer.judge.dto.TestCaseResult;
import com.interviewer.judge.service.Judge0Client.JudgeExecutionResult;
import com.interviewer.question.entity.ProblemEntity;
import com.interviewer.question.repository.ProblemRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orchestrates code execution across sample tests, hidden submit tests, and custom stdin.
 */
@Service
public class JudgeService {

    private final Judge0Client judge0Client;
    private final ProblemRepository problemRepository;
    private final ObjectMapper objectMapper;

    public JudgeService(
            Judge0Client judge0Client,
            ProblemRepository problemRepository,
            ObjectMapper objectMapper) {
        this.judge0Client = judge0Client;
        this.problemRepository = problemRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public RunTestsResponse runTests(RunTestsRequest request) {
        int languageId = judge0Client.resolveLanguageId(request.language());
        String mode = normalizeMode(request.mode());

        if ("custom".equals(mode)) {
            return runCustom(languageId, request);
        }

        if (request.problemSlug() == null || request.problemSlug().isBlank()) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "problemSlug is required for sample/submit mode");
        }

        ProblemEntity problem = problemRepository.findBySlug(request.problemSlug().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found: " + request.problemSlug()));

        boolean hidden = "submit".equals(mode);
        String testsJson = hidden ? problem.getHiddenTestsJson() : problem.getSampleTestsJson();
        List<TestSpec> tests = parseTests(testsJson);
        if (tests.isEmpty()) {
            throw new BadRequestException(ErrorCode.BAD_REQUEST, "No test cases configured for this problem");
        }

        String sourceCode = combineCode(problem.getFixedPreamble(), request.code());
        List<TestCaseResult> results = new ArrayList<>(tests.size());

        int passedCount = 0;
        Integer maxRuntime = null;
        Integer maxMemory = null;
        String firstFailureStatus = null;

        for (int i = 0; i < tests.size(); i++) {
            TestSpec spec = tests.get(i);
            JudgeExecutionResult exec = judge0Client.execute(languageId, sourceCode, spec.stdin(), spec.expected());

            if (exec.passed()) {
                passedCount++;
            } else if (firstFailureStatus == null) {
                firstFailureStatus = exec.status();
            }

            if (exec.runtimeMs() != null) {
                maxRuntime = maxRuntime == null ? exec.runtimeMs() : Math.max(maxRuntime, exec.runtimeMs());
            }
            if (exec.memoryKb() != null) {
                maxMemory = maxMemory == null ? exec.memoryKb() : Math.max(maxMemory, exec.memoryKb());
            }

            results.add(new TestCaseResult(
                    i + 1,
                    hidden,
                    exec.passed(),
                    exec.status(),
                    hidden ? null : spec.stdin(),
                    hidden ? null : spec.expected(),
                    hidden ? null : exec.stdout(),
                    exec.stderr(),
                    exec.compileOutput(),
                    exec.runtimeMs(),
                    exec.memoryKb()));

            // Stop early on compilation error to avoid repeating identical compiler errors.
            if ("Compilation Error".equalsIgnoreCase(exec.status())) {
                break;
            }
        }

        String overallStatus = (passedCount == tests.size())
                ? "Accepted"
                : (firstFailureStatus != null ? firstFailureStatus : "Wrong Answer");

        return new RunTestsResponse(
                mode,
                request.language(),
                overallStatus,
                passedCount,
                tests.size(),
                maxRuntime,
                maxMemory,
                results);
    }

    private RunTestsResponse runCustom(int languageId, RunTestsRequest request) {
        String stdin = request.customStdin() == null ? "" : request.customStdin();
        JudgeExecutionResult exec = judge0Client.execute(languageId, request.code(), stdin, null);

        TestCaseResult result = new TestCaseResult(
                1,
                false,
                exec.passed(),
                exec.status(),
                stdin,
                null,
                exec.stdout(),
                exec.stderr(),
                exec.compileOutput(),
                exec.runtimeMs(),
                exec.memoryKb());

        return new RunTestsResponse(
                "custom",
                request.language(),
                exec.status(),
                exec.passed() ? 1 : 0,
                1,
                exec.runtimeMs(),
                exec.memoryKb(),
                List.of(result));
    }

    private String normalizeMode(String mode) {
        if (mode == null || mode.isBlank()) {
            return "sample";
        }
        String lower = mode.toLowerCase(Locale.ROOT).trim();
        if (!lower.equals("sample") && !lower.equals("submit") && !lower.equals("custom")) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Invalid mode. Use sample, submit, or custom");
        }
        return lower;
    }

    private String combineCode(String preamble, String userCode) {
        if (preamble == null || preamble.isBlank()) {
            return userCode;
        }
        return preamble + "\n" + userCode;
    }

    private List<TestSpec> parseTests(String json) {
        try {
            List<Map<String, Object>> raw = objectMapper.readValue(json, new TypeReference<>() {});
            return raw.stream()
                    .map(m -> new TestSpec(
                            m.get("stdin") == null ? "" : String.valueOf(m.get("stdin")),
                            m.get("expected") == null ? "" : String.valueOf(m.get("expected"))))
                    .toList();
        } catch (Exception ex) {
            return List.of();
        }
    }

    private record TestSpec(String stdin, String expected) {}
}
