package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Recommendations;

import java.util.List;

public interface RecommendationService {
    List<Recommendations> getRecommendationsForUser(String userId);

    Recommendations getActivityRecommendation(String activityId);
}
