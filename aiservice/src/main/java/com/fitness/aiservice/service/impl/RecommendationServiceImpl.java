package com.fitness.aiservice.service.impl;

import com.fitness.aiservice.model.Recommendations;
import com.fitness.aiservice.repo.RecommendationRepository;
import com.fitness.aiservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationRepository repository;

    @Override
    public List<Recommendations> getRecommendationsForUser(String userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public Recommendations getActivityRecommendation(String activityId) {
        return repository.findByActivityId(activityId).
                orElseThrow(() -> new RuntimeException("Activity not found: " + activityId));
    }
}
