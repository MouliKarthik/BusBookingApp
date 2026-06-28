package com.busgo.api.config;

import com.busgo.api.models.User;
import com.busgo.api.common.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final SessionService sessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();

        // Bypass check for static resources, swagger, and auth endpoints
        if (path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") ||
            path.equals("/api/auth/login") || path.equals("/api/auth/register") ||
            !path.startsWith("/api")) {
            return true;
        }

        // Options preflight requests can bypass
        if (request.getMethod().equalsIgnoreCase("OPTIONS")) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.trim().isEmpty()) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Missing Authorization Header");
            return false;
        }

        String token = authHeader.trim();
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        User user = sessionService.getSessionUser(token);
        if (user == null) {
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid or Expired Session Token");
            return false;
        }

        request.setAttribute("currentUser", user);
        return true;
    }
}
