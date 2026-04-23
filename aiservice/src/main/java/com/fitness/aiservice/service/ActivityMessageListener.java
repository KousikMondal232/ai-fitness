package com.fitness.aiservice.service;

import com.fitness.aiservice.entity.Activities;
import com.fitness.aiservice.entity.Recommendation;
import com.fitness.aiservice.repo.RecommendationRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ActivityAiService activityAiService;
    private final RecommendationRepo recommendationRepo;


    @KafkaListener(topics = "${kafka.topic.name}", groupId = "activity-processor-group")
    public void processActivity(Activities activities){
        log.info("Received Activity for processing:{}" ,activities.getUserId());
        Recommendation recommendation= activityAiService.generateRecommendation(activities);
        recommendationRepo.save(recommendation);

    }
}
