package com.fitness.activityservice.service.impl;

import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import com.fitness.activityservice.service.ActivityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository repository;
    private final UserValidateService validateService;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Override
    public ActivityResponse create(ActivityRequest requestDTO) {
        boolean validUser = validateService.validateUser(requestDTO.getUserId());
        if (!validUser) {
            throw new RuntimeException("User is not valid" + requestDTO.getUserId());
        }
        Activity activitySaved = repository.save(mapToEntity(requestDTO));
        //Publish to Rabbit MQ Queue Before Sending the Response
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, activitySaved);
        } catch (Exception e) {
            log.error("Failed to Publish message to Rabbit MQ: ", e);
        }
        return mapToResponse(activitySaved);
    }

    @Override
    public ActivityResponse getById(String id) {
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Activity not found"));
    }

    @Override
    public Page<ActivityResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    public ActivityResponse update(String id, ActivityRequest requestDTO) {
        Activity existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Activity not found"));
        existing.setUserId(requestDTO.getUserId());
        existing.setType(requestDTO.getType());
        existing.setDuration(requestDTO.getDuration());
        existing.setCaloriesBurned(requestDTO.getCaloriesBurned());
        existing.setStartTime(requestDTO.getStartTime());
        existing.setAdditionalMetrics(requestDTO.getAdditionalMetrics());
        return mapToResponse(repository.save(existing));
    }

    @Override
    public void delete(String id) {
        repository.deleteById(id);
    }

    @Override
    public List<ActivityResponse> getAllActivitiesByUserId(String userId) {
        List<Activity> userActivities = repository.findByUserId(userId);
        return userActivities.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Activity mapToEntity(ActivityRequest dto) {
        return Activity.builder()
                .userId(dto.getUserId())
                .type(dto.getType())
                .duration(dto.getDuration())
                .caloriesBurned(dto.getCaloriesBurned())
                .startTime(dto.getStartTime())
                .additionalMetrics(dto.getAdditionalMetrics())
                .build();
    }

    private ActivityResponse mapToResponse(Activity entity) {
        return ActivityResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .type(entity.getType())
                .duration(entity.getDuration())
                .caloriesBurned(entity.getCaloriesBurned())
                .startTime(entity.getStartTime())
                .additionalMetrics(entity.getAdditionalMetrics())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
