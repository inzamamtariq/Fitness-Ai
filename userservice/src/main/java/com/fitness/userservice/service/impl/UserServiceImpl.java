package com.fitness.userservice.service.impl;


import com.fitness.userservice.dto.UserRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.mapper.UserMapper;
import com.fitness.userservice.model.User;
import com.fitness.userservice.repository.UserRepository;
import com.fitness.userservice.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateKeyException("Email already in use: " + request.email());
        }
        User u = new User();
        u.setEmail(request.email().toLowerCase().trim());
        u.setPassword(passwordEncoder.encode(request.password()));
        u.setFirstName(request.firstName());
        u.setLastName(request.lastName());
        User saved = userRepository.save(u);
        return UserMapper.toResponse(saved);
    }

    @Override
    public UserResponse getById(String id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
        return UserMapper.toResponse(u);
    }

    @Override
    public Page<UserResponse> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserMapper::toResponse);
    }

    @Override
    public UserResponse update(String id, UserRequest request) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
        u.setFirstName(request.firstName());
        u.setLastName(request.lastName());
        return UserMapper.toResponse(userRepository.save(u));
    }

    @Override
    public void delete(String id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User not found: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public boolean existById(String userId) {
        return userRepository.existsById(userId);
    }
}
