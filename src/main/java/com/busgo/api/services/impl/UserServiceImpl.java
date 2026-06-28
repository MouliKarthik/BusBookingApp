package com.busgo.api.services.impl;

import com.busgo.api.common.HashUtil;
import com.busgo.api.common.SessionService;
import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.dtos.request.UserLoginRequest;
import com.busgo.api.dtos.request.UserRegisterRequest;
import com.busgo.api.dtos.response.UserResponse;
import com.busgo.api.models.User;
import com.busgo.api.models.UserRole;
import com.busgo.api.repositories.UserRepository;
import com.busgo.api.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final SessionService sessionService;

    @Override
    @Transactional
    public UserResponse register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        UserRole role = UserRole.CUSTOMER;
        if (request.getRole() != null) {
            try {
                role = UserRole.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Keep CUSTOMER
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(HashUtil.hashPassword(request.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);
        String token = sessionService.generateSession(savedUser);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                token
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse login(UserLoginRequest request) {
        User user = userRepository.findByUsername(request.getUsernameOrEmail())
                .or(() -> userRepository.findByEmail(request.getUsernameOrEmail()))
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        String hashedInputPassword = HashUtil.hashPassword(request.getPassword());
        if (!user.getPassword().equals(hashedInputPassword)) {
            throw new BadRequestException("Invalid username or password");
        }

        String token = sessionService.generateSession(user);

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                token
        );
    }
}
