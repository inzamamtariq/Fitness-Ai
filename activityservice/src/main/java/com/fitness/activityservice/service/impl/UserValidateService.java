package com.fitness.activityservice.service.impl;

import jakarta.ws.rs.BadRequestException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserValidateService {

    private final WebClient userServiceWebClient;

    public boolean validateUser(String userId) {
        try {
            System.out.println("Inside validateUser");
            return Boolean.TRUE.equals(userServiceWebClient.get().
                    uri("/api/users/{userId}/validate", userId).
                    retrieve().
                    bodyToMono(Boolean.class).
                    block());
        } catch (WebClientResponseException e) {
            if (e.getRawStatusCode() == HttpStatus.NOT_FOUND.value()) {
                throw new NoSuchElementException("User not found: " + userId);
            } else if (e.getRawStatusCode() == HttpStatus.BAD_REQUEST.value()) {
                throw new BadRequestException("User Id is Wrong or not valid" + userId);
            }
        }
        return false;
    }
}
