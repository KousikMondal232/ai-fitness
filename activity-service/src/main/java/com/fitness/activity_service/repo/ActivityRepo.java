package com.fitness.activity_service.repo;

import com.fitness.activity_service.entites.Activities;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityRepo extends MongoRepository<Activities,String> {
}
