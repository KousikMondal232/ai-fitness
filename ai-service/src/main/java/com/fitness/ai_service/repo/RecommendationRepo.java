package com.fitness.ai_service.repo;

import com.fitness.ai_service.entity.Recommendation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RecommendationRepo extends MongoRepository<Recommendation, String> {
    List<Recommendation> findByUserId(String userId);

    Optional <Recommendation> findByActivityId(String activityId);
}
