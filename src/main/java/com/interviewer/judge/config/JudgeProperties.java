package com.interviewer.judge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Type-safe binding for {@code app.judge0.*} sandbox configuration.
 */
@Component
@ConfigurationProperties(prefix = "app.judge0")
public class JudgeProperties {

    private String baseUrl = "http://localhost:2358";
    private String apiKey;
    private double cpuTimeLimit = 5.0;
    private int memoryLimitKb = 262_144;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public double getCpuTimeLimit() {
        return cpuTimeLimit;
    }

    public void setCpuTimeLimit(double cpuTimeLimit) {
        this.cpuTimeLimit = cpuTimeLimit;
    }

    public int getMemoryLimitKb() {
        return memoryLimitKb;
    }

    public void setMemoryLimitKb(int memoryLimitKb) {
        this.memoryLimitKb = memoryLimitKb;
    }
}
