package com.busgo.api.services;

import com.busgo.api.dtos.request.UserLoginRequest;
import com.busgo.api.dtos.request.UserRegisterRequest;
import com.busgo.api.dtos.response.UserResponse;

public interface UserService {
    UserResponse register(UserRegisterRequest request);
    UserResponse login(UserLoginRequest request);
}
