package com.fitness.activityservice.repository;

import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.model.ActivityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityRepository extends MongoRepository<Activity, String> {
    List<Activity> findByUserId(String userId);

    Page<Activity> findByType(ActivityType type, Pageable pageable);

    Page<Activity> findByStartTimeBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
}
