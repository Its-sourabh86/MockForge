package com.interviewer.judge.dto;

/**
 * Execution outcome for a single sample, hidden, or custom test case.
 */
public record TestCaseResult(
        int index,
        boolean hidden,
        boolean passed,
        String status,
        String stdin,
        String expectedOutput,
        String actualOutput,
        String stderr,
        String compileOutput,
        Integer runtimeMs,
        Integer memoryKb) {
}
