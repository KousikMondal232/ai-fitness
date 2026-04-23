package com.fitness.ai_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.ai_service.entity.Activities;
import com.fitness.ai_service.entity.Recommendation;
import com.fitness.ai_service.repo.RecommendationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAiService {
    private final GeminiService geminiService;
    private final RecommendationRepo recommendationRepo;
    public  Recommendation  generateRecommendation(Activities activities){
        String prompt = createPromptForActivity(activities);
        String aiResponse = geminiService.getRecommendation(prompt);
        log.info("ai response: {}", aiResponse);
        return processAIResponse(activities, aiResponse);


    }

    private Recommendation processAIResponse(Activities activities, String aiResponse) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(aiResponse);

            JsonNode textNode = rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .get("parts")
                    .get(0)
                    .path("text");

            String jsonContent = textNode.asText()
                    .replace("\n", " ")
                    .replace("\t", "")
                    .trim();
            //log.info("CLEANED AI: {} ", jsonContent);
            JsonNode analysisJson = mapper.readTree(jsonContent);
            JsonNode analysisNode = analysisJson.path("analysis");
            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis, analysisNode,"overall", "Overall:");
            addAnalysisSection(fullAnalysis, analysisNode,"pace", "Pace:");
            addAnalysisSection(fullAnalysis, analysisNode,"heartRate", "Hart Rate:");
            addAnalysisSection(fullAnalysis, analysisNode,"caloriesBurned", "Calories Burned:");

            List<String> improvements = extractImprovements(analysisJson.path("improvements"));
            List<String> suggestions = extractsSuggestions(analysisJson.path("suggestions"));
            List<String> safety = extractSafety(analysisJson.path("safety"));
            return  Recommendation.builder()
                    .activityId(activities.getId())
                    .userId(activities.getUserId())
                    .type(activities.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestion(suggestions)
                    .safety(safety)
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return createDefaultRecommendation(activities);

        }

    }private Recommendation createDefaultRecommendation(Activities activities) {
        return Recommendation.builder()
                .activityId(activities.getId())
                .userId(activities.getUserId())
                .type(activities.getType())
                .recommendation("Unable to generate detailed analysis")
                .improvements(Collections.singletonList("Continue with your current routine"))
                .suggestion(Collections.singletonList("Consider consulting a fitness professional"))
                .safety(Arrays.asList(
                        "Always warm up before exercise",
                        "Stay hydrated",
                        "Listen to your body"
                ))
                .build();
    }


    private List<String> extractSafety(JsonNode safetyNode) {
        List<String> safety = new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item->safety.add(item.asText()));
        }
        return safety.isEmpty()?
                Collections.singletonList("Follow general safety guidelines"):
                safety;

    }

    private List<String> extractsSuggestions(JsonNode improvementsNode) {
        List<String> suggestions = new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(suggestion->{
                String workout = suggestion.path("workout").asText();
                String description = suggestion.path("description").asText();
                suggestions.add(String.format("%s: %s", workout , description));
            });
        }
        return suggestions.isEmpty()?
                Collections.singletonList("No specific improvements provided"):
                suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements = new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(improvement->{
                String area = improvement.path("area").asText();
                String detail = improvement.path("recommendation").asText();
                improvements.add(String.format("%s: %s", area , detail));
            });
        }
        return improvements.isEmpty()?
                Collections.singletonList("No specific improvements provided"):
                improvements;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
        if(!analysisNode.path(key).isMissingNode()){
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }

    public String createPromptForActivity(Activities activities){
        return String.format(
                """
        Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
        {
          "analysis": {
            "overall": "Overall analysis here",
            "pace": "Pace analysis here",
            "heartRate": "Heart rate analysis here",
            "caloriesBurned": "Calories analysis here"
          },
          "improvements": [
            {
              "area": "Area name",
              "recommendation": "Detailed recommendation"
            }
          ],
          "suggestions": [
            {
              "workout": "Workout name",
              "description": "Detailed workout description"
            }
          ],
          "safety": [
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:
        Activity Type: %s
        Duration: %d minutes
        Calories Burned: %d
        Additional Metrics: %s
        
        Provide detailed analysis focusing on performance, improvements, next workout suggestions, and safety guidelines.
        Ensure the response follows the EXACT JSON format shown above.
        """,
                activities.getType(),
                activities.getDuration(),
                activities.getCaloriesBurned(),
                activities.getAdditionalMetrics()

        );


    }
}
