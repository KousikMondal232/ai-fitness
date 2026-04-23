package com.fitness.ai_service.service;

import com.fitness.ai_service.entity.Activities;
import com.fitness.ai_service.entity.Recommendation;
import com.fitness.ai_service.repo.RecommendationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ActivityAiService activityAiService;
    private final RecommendationRepo recommendationRepo;


    @KafkaListener(topics = "${kafka.topic.name}", groupId = "activity-processor-group")
    public void processActivity(Activities activities){

        try {
            log.info("Processing activity: {}", activities.getUserId());

            Recommendation recommendation =
                    activityAiService.generateRecommendation(activities);

            Recommendation saved = recommendationRepo.save(recommendation);
            log.info("Saved to MongoDB with ID: {}", saved.getId());

        } catch (Exception e) {
            log.error("Error processing activity: {}", activities.getId(), e);

            // fallback → stop retry loop
            Recommendation fallback = Recommendation.builder()
                    .activityId(activities.getId())
                    .userId(activities.getUserId())
                    .type(activities.getType())
                    .recommendation("AI service unavailable, try later")
                    .improvements(List.of("Maintain consistency"))
                    .suggestion(List.of("Retry after some time"))
                    .safety(List.of("Stay hydrated"))
                    .build();

            recommendationRepo.save(fallback);
        }
    }
}
