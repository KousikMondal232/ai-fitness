package com.fitness.activity_service.service;

import com.fitness.activity_service.client.UserClient;
import com.fitness.activity_service.config.ModelMapperConfig;
import com.fitness.activity_service.dto.ActivityRequest;
import com.fitness.activity_service.dto.ActivityResponse;
import com.fitness.activity_service.dto.UserResponse;
import com.fitness.activity_service.entites.Activities;
import com.fitness.activity_service.repo.ActivityRepo;
import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class ActivityService {
    private final ActivityRepo activityRepo;
    private final ModelMapper modelMapper;
    private final UserClient userClient;
    private final KafkaTemplate<String, Activities> kafkaTemplate;

    @Value("${kafka.topic.name}")
    private String topicName;

    public ActivityResponse trackActivity(ActivityRequest request) {
        UserResponse user = userClient.getUser(request.getUserId());

        if (user == null) {
            throw new RuntimeException("User not found");
        }


        Activities activities = modelMapper.map(request, Activities.class);
        Activities saved = activityRepo.save(activities);

        try {
            kafkaTemplate.send(topicName, saved.getUserId(), saved);
        }catch (Exception e){
            e.printStackTrace();
        }

        return modelMapper.map(saved,ActivityResponse.class);
    }
}
