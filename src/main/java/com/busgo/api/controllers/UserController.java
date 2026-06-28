package com.busgo.api.controllers;

import com.busgo.api.dtos.response.UserResponse;
import com.busgo.api.models.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Endpoints for user profile lookup")
public class UserController {

    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Retrieves information about the currently logged in user")
    public ResponseEntity<UserResponse> getProfile(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        UserResponse response = new UserResponse(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getEmail(),
                currentUser.getRole().name(),
                token
        );
        return ResponseEntity.ok(response);
    }
}
