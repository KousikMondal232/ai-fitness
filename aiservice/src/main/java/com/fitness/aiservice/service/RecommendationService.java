package com.fitness.aiservice.service;

import com.fitness.aiservice.entity.Recommendation;
import com.fitness.aiservice.repo.RecommendationRepo;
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
