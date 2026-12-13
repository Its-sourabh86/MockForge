package com.interviewer.question.dto;

import java.util.List;

/**
 * Available companies, topics, and round types for the 3-step Setup Wizard.
 */
public record CompanyCatalogResponse(
        List<CompanyCount> companies,
        List<String> topics,
        List<String> roundTypes,
        List<String> difficulties) {

    public record CompanyCount(String name, long problemCount) {}
}
