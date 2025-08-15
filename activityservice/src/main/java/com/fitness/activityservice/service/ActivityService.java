package com.fitness.activityservice.service;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ActivityService {
    ActivityResponse create(ActivityRequest requestDTO);

    ActivityResponse getById(String id);

    Page<ActivityResponse> getAll(Pageable pageable);

    ActivityResponse update(String id, ActivityRequest requestDTO);

    void delete(String id);

    List<ActivityResponse> getAllActivitiesByUserId(String userId);
}
