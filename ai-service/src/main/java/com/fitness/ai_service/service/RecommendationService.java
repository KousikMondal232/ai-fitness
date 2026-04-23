package com.fitness.ai_service.service;

import com.fitness.ai_service.entity.Recommendation;
import com.fitness.ai_service.repo.RecommendationRepo;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
@RequiredArgsConstructor
@Service
public class RecommendationService {
    private final RecommendationRepo recommendationRepo;
    public List<Recommendation> getRecommendation(String userId) {
        return  recommendationRepo.findByUserId(userId);
    }

    public  Recommendation getActivityRecommendation(String activityId) {
        return recommendationRepo.findByActivityId(activityId)
                .orElseThrow(()->new RuntimeException("No recommendation foundd for activity :"+ activityId));
    }
}
