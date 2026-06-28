package com.busgo.api.controllers;

import com.busgo.api.dtos.request.RouteRequest;
import com.busgo.api.models.Route;
import com.busgo.api.models.User;
import com.busgo.api.models.UserRole;
import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.services.BusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Tag(name = "Route Management", description = "Endpoints for administering travel routes")
public class RouteController {

    private final BusService busService;

    private void checkAdmin(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Access denied: Admin role required");
        }
    }

    @PostMapping
    @Operation(summary = "Create a route (Admin Only)", description = "Adds a source-to-destination route")
    public ResponseEntity<Route> createRoute(@Valid @RequestBody RouteRequest request, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        Route route = busService.createRoute(request);
        return ResponseEntity.ok(route);
    }

    @GetMapping
    @Operation(summary = "Get all routes", description = "Retrieves a list of all available routes")
    public ResponseEntity<List<Route>> getAllRoutes() {
        return ResponseEntity.ok(busService.getAllRoutes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get route by ID", description = "Retrieves details of a single route")
    public ResponseEntity<Route> getRouteById(@PathVariable Long id) {
        return ResponseEntity.ok(busService.getRouteById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete route by ID (Admin Only)", description = "Removes a route from the system")
    public ResponseEntity<String> deleteRoute(@PathVariable Long id, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        busService.deleteRoute(id);
        return ResponseEntity.ok("Route deleted successfully");
    }
}
