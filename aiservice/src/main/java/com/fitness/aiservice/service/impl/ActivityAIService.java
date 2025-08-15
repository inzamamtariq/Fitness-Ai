package com.fitness.aiservice.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAIService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final GeminiService geminiService;
    private final ObjectMapper mapper = new ObjectMapper();

    public Recommendations generateRecommendation(Activity activity) {
        validate(activity);
        String prompt = createPromptForActivity(activity);
        String aiResponse = geminiService.getAnswer(prompt);
        return processAiResponse(activity, aiResponse);
    }

    private Recommendations processAiResponse(Activity activity, String aiResponse) {
        try {
            JsonNode root = mapper.readTree(aiResponse);

            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            if (!parts.isArray() || parts.isEmpty()) {
                log.error("No parts[] in AI response: {}", aiResponse);
                return generateDefaultRecommendation(activity);
            }

            String jsonContent = null;
            for (JsonNode part : parts) {
                JsonNode textNode = part.get("text");
                if (textNode == null || textNode.isNull()) continue;

                String t = textNode.asText().trim();
                if (t.isEmpty()) continue;

                String s = t
                        .replaceFirst("(?s)^```json\\s*", "")
                        .replaceFirst("(?s)^```\\s*", "")
                        .replaceFirst("(?s)\\s*```\\s*$", "")
                        .trim();

                if (s.startsWith("{") || s.startsWith("[")) {
                    jsonContent = s;
                    break;
                }
            }
            if (jsonContent == null) {
                log.error("Could not find JSON content in parts[]. Full response: {}", aiResponse);
                return generateDefaultRecommendation(activity);
            }

            JsonNode payload = mapper.readTree(jsonContent);
            JsonNode analysisNode = payload.path("analysis");

            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysis(analysisNode, fullAnalysis, "overall", "Overall: ");
            addAnalysis(analysisNode, fullAnalysis, "pace", "Pace: ");
            addAnalysis(analysisNode, fullAnalysis, "heartRate", "Heart Rate: ");
            addAnalysis(analysisNode, fullAnalysis, "caloriesBurned", "Calories Burned: ");

            List<String> improvements = extractImprovements(payload.path("improvements"));
            List<String> suggestions = extractSuggestion(payload.path("suggestions"));
            List<String> safety = extractSafety(payload.path("safety"));

            return Recommendations.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("PARSE FAILED WITH AI RESPONSE: {}", aiResponse, e);
            return generateDefaultRecommendation(activity);
        }
    }

    private Recommendations generateDefaultRecommendation(Activity activity) {
        return Recommendations.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("Unable to generate any detail Analysis")
                .improvements(Collections.singletonList("Continue with your current routine"))
                .suggestions(Collections.singletonList("For more suggestions please consult a professional"))
                .safety(Arrays.asList("Always warm up before exercise", "Stay Hydrated", "Listen to your body"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafety(JsonNode safetyNode) {
        List<String> safety = new ArrayList<>();
        if (safetyNode.isArray()) {
            for (JsonNode node : safetyNode) {
                safety.add(node.asText());
            }
        }
        return safety.isEmpty() ?
                Collections.singletonList("No Safety Precautions Provided") :
                safety;
    }

    private List<String> extractSuggestion(JsonNode suggestionNode) {
        List<String> suggestions = new ArrayList<>();
        if (suggestionNode.isArray()) {
            suggestionNode.forEach(suggestion -> {
                String workOut = suggestion.path("workout").asText();
                String description = suggestion.path("description").asText();
                suggestions.add(String.format("%s: %s)", workOut, description));
            });
        }
        return suggestions.isEmpty() ?
                Collections.singletonList("No Suggestion Required") :
                suggestions;
    }

    private List<String> extractImprovements(JsonNode improvements) {
        List<String> improvementList = new ArrayList<>();
        if (improvements.isArray()) {
            improvements.forEach(improvement -> {
                String area = improvement.path("area").asText();
                String recommendation = improvement.path("recommendation").asText();
                improvementList.add(String.format("%s (%s)", area, recommendation));
            });
        }
        return improvementList.isEmpty() ?
                Collections.singletonList("No Specific Improvements Mentioned") :
                improvementList;
    }

    private void addAnalysis(JsonNode analysisNode, StringBuilder fullAnalysis, String key, String prefix) {
        if (!analysisNode.path(key).isMissingNode()) {
            fullAnalysis.append(prefix)
                    .append(key)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }


    private void validate(Activity a) {
        if (a == null) throw new IllegalArgumentException("Activity must not be null");
        if (isBlank(a.getType())) throw new IllegalArgumentException("Activity.type is required");
        if (a.getDuration() == null || a.getDuration() <= 0)
            throw new IllegalArgumentException("Activity.duration (minutes) must be > 0");
        if (a.getCaloriesBurned() == null || a.getCaloriesBurned() < 0)
            throw new IllegalArgumentException("Activity.caloriesBurned must be >= 0");
        if (a.getStartTime() == null) throw new IllegalArgumentException("Activity.startTime is required");
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String createPromptForActivity(Activity a) {

        // Keep keys consistent (camelCase) and require JSON-only output
        return String.format("""
                        You are a fitness coach. Return ONLY the following JSON (no prose, no extra keys).
                        
                        {
                          "analysis": {
                            "overall": "…",
                            "pace": "…",
                            "heartRate": "…",
                            "caloriesBurned": "…"
                          },
                          "improvements": [
                            { "area": "…", "recommendation": "…" }
                          ],
                          "suggestions": [
                            { "workout": "…", "description": "…" }
                          ],
                          "safety": ["…", "…"]
                        }
                        
                        Context (inputs):
                        - activityType: %s
                        - durationMinutes: %d
                        - caloriesBurnedKcal: %d
                        - startTimeLocal: %s
                        - additionalMetricsJson: %s
                        
                        Guidance:
                        - Base analysis strictly on provided metrics. If a metric is absent, infer cautiously and state assumptions.
                        - Keep advice actionable, specific, and safe.
                        - Tailor pace/HR comments only if related metrics exist.
                        """,
                a.getType(),
                a.getDuration(),
                a.getCaloriesBurned(),
                a.getStartTime(),
                a.getAdditionalMetrics()
        );
    }
}
