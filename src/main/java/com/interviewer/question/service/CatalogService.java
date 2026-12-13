package com.interviewer.question.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.question.dto.CompanyCatalogResponse;
import com.interviewer.question.dto.CompanyCatalogResponse.CompanyCount;
import com.interviewer.question.dto.ProblemDetailResponse;
import com.interviewer.question.dto.ProblemSummaryResponse;
import com.interviewer.question.dto.SuggestedFormatResponse;
import com.interviewer.question.entity.ProblemEntity;
import com.interviewer.question.repository.ProblemRepository;
import com.interviewer.resume.entity.ResumeEntity;
import com.interviewer.resume.repository.ResumeRepository;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides problem catalog filtering, company/topic metadata, and personalized round suggestions.
 */
@Service
public class CatalogService {

    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ObjectMapper objectMapper;

    public CatalogService(
            ProblemRepository problemRepository,
            UserRepository userRepository,
            ResumeRepository resumeRepository,
            ObjectMapper objectMapper) {
        this.problemRepository = problemRepository;
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> listProblems(
            String roundType,
            String difficulty,
            String company,
            String topic) {
        return problemRepository.findAll().stream()
                .filter(p -> matchesIgnoreCase(p.getRoundType(), roundType))
                .filter(p -> matchesIgnoreCase(p.getDifficulty(), difficulty))
                .filter(p -> containsIgnoreCase(readStringList(p.getCompaniesJson()), company))
                .filter(p -> containsIgnoreCase(readStringList(p.getTopicsJson()), topic))
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblemBySlug(String slug) {
        ProblemEntity entity = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found: " + slug));
        return toDetail(entity);
    }

    @Transactional(readOnly = true)
    public CompanyCatalogResponse getCompanyCatalog() {
        List<ProblemEntity> all = problemRepository.findAll();
        Map<String, Long> companyCounts = new HashMap<>();
        Set<String> topics = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        for (ProblemEntity p : all) {
            for (String company : readStringList(p.getCompaniesJson())) {
                companyCounts.merge(company, 1L, Long::sum);
            }
            topics.addAll(readStringList(p.getTopicsJson()));
        }

        List<CompanyCount> sortedCompanies = companyCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(e -> new CompanyCount(e.getKey(), e.getValue()))
                .toList();

        return new CompanyCatalogResponse(
                sortedCompanies,
                List.copyOf(topics),
                List.of("dsa", "sql", "system_design", "frontend", "resume", "behavioral"),
                List.of("Easy", "Medium", "Hard"));
    }

    @Transactional(readOnly = true)
    public SuggestedFormatResponse suggestFormat(UUID userId) {
        String targetRole = userRepository.findById(userId)
                .map(UserEntity::getTargetRole)
                .orElse("");
        ResumeEntity resume = resumeRepository
                .findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)
                .orElse(null);

        boolean experienced = resume != null && resume.isExperienced();
        String resumeText = resume != null && resume.getExtractedText() != null
                ? resume.getExtractedText().toLowerCase(Locale.ROOT)
                : "";
        String roleLower = targetRole == null ? "" : targetRole.toLowerCase(Locale.ROOT);

        String suggestedLanguage = detectLanguage(resumeText, roleLower);

        if (roleLower.contains("frontend") || roleLower.contains("react") || roleLower.contains("ui")) {
            return new SuggestedFormatResponse(
                    "frontend",
                    experienced ? "Hard" : "Medium",
                    "ananya",
                    "javascript",
                    "Matched your Frontend target role with practical UI & React problem solving.");
        }

        if (experienced && (roleLower.contains("senior") || roleLower.contains("sde 2") || roleLower.contains("backend") || roleLower.contains("architect"))) {
            return new SuggestedFormatResponse(
                    "system_design",
                    "Medium",
                    "vikram",
                    suggestedLanguage,
                    "Based on your experienced profile, System Design + architecture trade-offs are high-impact.");
        }

        if (resume == null) {
            return new SuggestedFormatResponse(
                    "dsa",
                    "Easy",
                    "arjun",
                    suggestedLanguage,
                    "Great warm-up DSA round while you complete your resume upload.");
        }

        return new SuggestedFormatResponse(
                "dsa",
                experienced ? "Hard" : "Medium",
                "arjun",
                suggestedLanguage,
                "Recommended core DSA coding round tailored for " + (targetRole == null || targetRole.isBlank() ? "SDE" : targetRole) + ".");
    }

    private String detectLanguage(String resumeText, String roleLower) {
        if (roleLower.contains("frontend") || roleLower.contains("react")) {
            return "javascript";
        }
        if (resumeText.contains("python")) {
            return "python";
        }
        if (resumeText.contains("c++")) {
            return "cpp";
        }
        if (resumeText.contains("javascript") || resumeText.contains("typescript")) {
            return "javascript";
        }
        return "java";
    }

    private ProblemSummaryResponse toSummary(ProblemEntity p) {
        return new ProblemSummaryResponse(
                p.getId(),
                p.getSlug(),
                p.getTitle(),
                p.getRoundType(),
                p.getDifficulty(),
                readStringList(p.getCompaniesJson()),
                readStringList(p.getTopicsJson()));
    }

    private ProblemDetailResponse toDetail(ProblemEntity p) {
        return new ProblemDetailResponse(
                p.getId(),
                p.getSlug(),
                p.getTitle(),
                p.getRoundType(),
                p.getDifficulty(),
                readStringList(p.getCompaniesJson()),
                readStringList(p.getTopicsJson()),
                p.getStatement(),
                readObjectList(p.getExamplesJson()),
                readStringList(p.getConstraintsJson()),
                readStringMap(p.getStarterCodeJson()),
                readObjectList(p.getSampleTestsJson()));
    }

    private boolean matchesIgnoreCase(String actual, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return actual != null && actual.equalsIgnoreCase(filter.trim());
    }

    private boolean containsIgnoreCase(List<String> items, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        String needle = filter.trim().toLowerCase(Locale.ROOT);
        return items.stream().anyMatch(item -> item.toLowerCase(Locale.ROOT).equals(needle));
    }

    private List<String> readStringList(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }

    private List<Map<String, Object>> readObjectList(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }

    private Map<String, String> readStringMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
