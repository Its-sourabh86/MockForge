package com.interviewer.resume.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewer.config.LlmProperties;
import com.interviewer.resume.dto.AtsCheckItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Evaluates extracted resume text across 10 structured ATS checks using Gemini's
 * JSON-schema mode via Spring {@link RestClient}, with a deterministic local fallback
 * when {@code GEMINI_API_KEY} is not configured.
 */
@Component
public class GeminiAtsClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiAtsClient.class);

    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b\\d+(%|x|ms|s|k|m|\\+)?\\b", Pattern.CASE_INSENSITIVE);

    private final LlmProperties llmProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public GeminiAtsClient(LlmProperties llmProperties, ObjectMapper objectMapper, RestClient.Builder restClientBuilder) {
        this.llmProperties = llmProperties;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder.baseUrl(llmProperties.getGeminiBaseUrl()).build();
    }

    public AtsEvaluation evaluate(String resumeText, boolean experienced, String targetRole) {
        if (!llmProperties.hasGeminiKey()) {
            log.info("GEMINI_API_KEY not configured; running deterministic fallback ATS scorer");
            return fallbackEvaluate(resumeText, experienced, targetRole);
        }

        try {
            Map<String, Object> requestBody = buildGeminiRequest(resumeText, experienced, targetRole);
            String rawResponse = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent?key={key}",
                            llmProperties.getGeminiModel(),
                            llmProperties.getGeminiApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            return parseGeminiResponse(rawResponse);
        } catch (Exception ex) {
            log.warn("Gemini ATS call failed ({}); falling back to heuristic ATS scorer", ex.getMessage());
            return fallbackEvaluate(resumeText, experienced, targetRole);
        }
    }

    private Map<String, Object> buildGeminiRequest(String resumeText, boolean experienced, String targetRole) {
        String truncated = resumeText.length() > 12_000 ? resumeText.substring(0, 12_000) : resumeText;
        String role = (targetRole == null || targetRole.isBlank()) ? "Software Engineer" : targetRole.trim();
        String level = experienced ? "Experienced candidate" : "Fresher / Student";

        String prompt = """
                You are an expert Indian tech recruiter and ATS (Applicant Tracking System) evaluator.
                Evaluate the following resume for a %s targeting the role: "%s".

                Score the resume out of 100 across EXACTLY these 10 checks (each check scored 0 to 10; passed=true if check score >= 7):
                1. contact_info: Contact Info & Links (email, phone, GitHub/LinkedIn)
                2. education: Education & Academics (degree, college, grad year / CGPA)
                3. skills_clarity: Technical Skills Clarity & Grouping
                4. experience_impact: Work Experience / Internships Impact
                5. projects_depth: Projects & Tech Stack Depth
                6. quantified_metrics: Quantified Achievements (numbers, %%, latency, scale)
                7. action_verbs: Strong Action Verbs & Concise Bullets
                8. ats_formatting: ATS-Friendly Structure & Section Headings
                9. grammar_consistency: Grammar, Spelling & Formatting Consistency
                10. role_alignment: Alignment with Target Role (%s)

                Also provide 3 to 5 specific, actionable improvement suggestions.

                Resume Text:
                \"\"\"
                %s
                \"\"\"
                """.formatted(level, role, role, truncated);

        Map<String, Object> checkItemSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "key", Map.of("type", "STRING"),
                        "label", Map.of("type", "STRING"),
                        "passed", Map.of("type", "BOOLEAN"),
                        "score", Map.of("type", "INTEGER"),
                        "feedback", Map.of("type", "STRING")),
                "required", List.of("key", "label", "passed", "score", "feedback"));

        Map<String, Object> responseSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "score", Map.of("type", "INTEGER"),
                        "checks", Map.of("type", "ARRAY", "items", checkItemSchema),
                        "suggestions", Map.of("type", "ARRAY", "items", Map.of("type", "STRING"))),
                "required", List.of("score", "checks", "suggestions"));

        return Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "temperature", 0.2,
                        "responseMimeType", "application/json",
                        "responseSchema", responseSchema));
    }

    private AtsEvaluation parseGeminiResponse(String rawResponse) throws Exception {
        JsonNode root = objectMapper.readTree(rawResponse);
        String jsonText = root.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asText();

        JsonNode parsed = objectMapper.readTree(jsonText);

        List<AtsCheckItem> checks = new ArrayList<>();
        for (JsonNode node : parsed.path("checks")) {
            int checkScore = clamp(node.path("score").asInt(0), 0, 10);
            checks.add(new AtsCheckItem(
                    node.path("key").asText("check"),
                    node.path("label").asText("ATS Check"),
                    node.path("passed").asBoolean(checkScore >= 7),
                    checkScore,
                    node.path("feedback").asText("")));
        }

        List<String> suggestions = new ArrayList<>();
        for (JsonNode s : parsed.path("suggestions")) {
            String text = s.asText("").trim();
            if (!text.isEmpty()) {
                suggestions.add(text);
            }
        }

        int totalScore = clamp(parsed.path("score").asInt(0), 0, 100);
        if (totalScore == 0 && !checks.isEmpty()) {
            totalScore = clamp(checks.stream().mapToInt(AtsCheckItem::score).sum(), 0, 100);
        }

        return new AtsEvaluation(totalScore, checks, suggestions, true);
    }

    private AtsEvaluation fallbackEvaluate(String text, boolean experienced, String targetRole) {
        String lower = text.toLowerCase(Locale.ROOT);
        List<AtsCheckItem> checks = new ArrayList<>(10);
        List<String> suggestions = new ArrayList<>();

        boolean hasEmail = EMAIL_PATTERN.matcher(text).find();
        boolean hasLinks = lower.contains("github.com") || lower.contains("linkedin.com");
        checks.add(item("contact_info", "Contact Info & Links", hasEmail && hasLinks,
                (hasEmail ? 5 : 0) + (hasLinks ? 5 : 0),
                hasEmail && hasLinks ? "Email and developer links found." : "Include email, phone, GitHub, and LinkedIn URLs."));

        boolean hasEdu = lower.contains("education") || lower.contains("b.tech") || lower.contains("bachelor") || lower.contains("university") || lower.contains("college");
        checks.add(item("education", "Education & Academics", hasEdu, hasEdu ? 8 : 4,
                hasEdu ? "Education section detected." : "Add a clear Education section with degree and graduation year."));

        boolean hasSkills = lower.contains("skills") || lower.contains("java") || lower.contains("python") || lower.contains("react") || lower.contains("sql");
        checks.add(item("skills_clarity", "Technical Skills Clarity", hasSkills, hasSkills ? 8 : 4,
                hasSkills ? "Technical skills are present." : "Group technical skills clearly (Languages, Frameworks, Databases, Tools)."));

        boolean hasExp = lower.contains("experience") || lower.contains("intern") || lower.contains("engineer");
        checks.add(item("experience_impact", "Experience / Internships", !experienced || hasExp, hasExp ? 8 : (experienced ? 3 : 6),
                hasExp ? "Experience/internship details detected." : "Highlight internships, freelance work, or open-source contributions."));

        boolean hasProjects = lower.contains("project");
        checks.add(item("projects_depth", "Projects & Tech Stack", hasProjects, hasProjects ? 8 : 4,
                hasProjects ? "Projects section found." : "Add 2–3 strong projects with architecture and tech stack details."));

        boolean hasMetrics = NUMBER_PATTERN.matcher(text).find() && (lower.contains("%") || lower.contains("ms") || lower.contains("users"));
        checks.add(item("quantified_metrics", "Quantified Achievements", hasMetrics, hasMetrics ? 8 : 4,
                hasMetrics ? "Quantified impact metrics detected." : "Add measurable numbers (e.g., reduced latency by 35%, handled 10k requests/day)."));
        if (!hasMetrics) {
            suggestions.add("Quantify your project/internship bullet points with numbers, percentages, or latency improvements.");
        }

        boolean hasVerbs = lower.contains("built") || lower.contains("designed") || lower.contains("implemented") || lower.contains("developed") || lower.contains("optimized");
        checks.add(item("action_verbs", "Action Verbs & Concise Bullets", hasVerbs, hasVerbs ? 8 : 5,
                hasVerbs ? "Strong action verbs used." : "Start bullets with strong action verbs like Built, Designed, Optimized, Implemented."));

        boolean hasHeadings = text.split("\n").length >= 10;
        checks.add(item("ats_formatting", "ATS-Friendly Formatting", hasHeadings, hasHeadings ? 8 : 5,
                hasHeadings ? "Multi-line structured layout detected." : "Use clear section headings and clean bullet points."));

        boolean reasonableLength = text.length() >= 400 && text.length() <= 8000;
        checks.add(item("grammar_consistency", "Length & Consistency", reasonableLength, reasonableLength ? 8 : 5,
                reasonableLength ? "Resume text length is well-balanced." : "Keep resume concise (1 page for freshers) with consistent formatting."));

        String role = (targetRole == null || targetRole.isBlank()) ? "software" : targetRole.toLowerCase(Locale.ROOT);
        boolean roleMatch = lower.contains(role.split("\\s+")[0]) || hasSkills;
        checks.add(item("role_alignment", "Target Role Alignment", roleMatch, roleMatch ? 8 : 5,
                roleMatch ? "Resume aligns with your target role." : "Tailor keywords and projects toward your target role."));

        if (!hasLinks) {
            suggestions.add("Add clickable GitHub and LinkedIn links in your header.");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("Configure GEMINI_API_KEY to unlock deep AI-powered resume critique.");
        }

        int total = clamp(checks.stream().mapToInt(AtsCheckItem::score).sum(), 0, 100);
        return new AtsEvaluation(total, checks, suggestions, false);
    }

    private AtsCheckItem item(String key, String label, boolean passed, int score, String feedback) {
        return new AtsCheckItem(key, label, passed, clamp(score, 0, 10), feedback);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public record AtsEvaluation(
            int score,
            List<AtsCheckItem> checks,
            List<String> suggestions,
            boolean aiPowered) {
    }
}
