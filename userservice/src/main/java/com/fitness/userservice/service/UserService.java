package com.fitness.userservice.service;

import com.fitness.userservice.dto.UserRequest;
import com.fitness.userservice.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface UserService {
    UserResponse create(UserRequest request);

    UserResponse getById(String id);

    Page<UserResponse> list(Pageable pageable);

    UserResponse update(String id, UserRequest request);

    void delete(String id);

    boolean existById(String userId);
}
