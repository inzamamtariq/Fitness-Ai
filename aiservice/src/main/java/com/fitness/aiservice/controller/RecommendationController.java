package com.fitness.aiservice.controller;

import com.fitness.aiservice.model.Recommendations;
import com.fitness.aiservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recommendation")
public class RecommendationController {

    private final RecommendationService service;

    @GetMapping("user/{userId}")
    public ResponseEntity<List<Recommendations>> getRecommendationsForUser(@PathVariable String userId) {
        return ResponseEntity.ok(service.getRecommendationsForUser(userId));
    }

    @GetMapping("activity/{activityId}")
    public ResponseEntity<Recommendations> getActivityRecommendation(@PathVariable String activityId) {
        return ResponseEntity.ok(service.getActivityRecommendation(activityId));
    }
}
