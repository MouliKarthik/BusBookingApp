package com.busgo.api.controllers;

import com.busgo.api.dtos.request.ScheduleRequest;
import com.busgo.api.dtos.response.ScheduleResponse;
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
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@Tag(name = "Schedule Management", description = "Endpoints for administering and searching travel schedules")
public class ScheduleController {

    private final BusService busService;

    private void checkAdmin(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Access denied: Admin role required");
        }
    }

    @PostMapping
    @Operation(summary = "Create a schedule (Admin Only)", description = "Links a bus and a route on a specific date and time")
    public ResponseEntity<ScheduleResponse> createSchedule(@Valid @RequestBody ScheduleRequest request, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        ScheduleResponse response = busService.createSchedule(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all schedules", description = "Retrieves all travel schedules")
    public ResponseEntity<List<ScheduleResponse>> getAllSchedules() {
        return ResponseEntity.ok(busService.getAllSchedules());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get schedule by ID", description = "Retrieves details and seat layout of a specific schedule")
    public ResponseEntity<ScheduleResponse> getScheduleById(@PathVariable Long id) {
        return ResponseEntity.ok(busService.getScheduleById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search travel schedules", description = "Search schedules by source, destination, and travel date (yyyy-MM-dd)")
    public ResponseEntity<List<ScheduleResponse>> searchSchedules(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date) {
        List<ScheduleResponse> results = busService.searchSchedules(source, destination, date);
        return ResponseEntity.ok(results);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete schedule by ID (Admin Only)", description = "Removes a schedule from the system")
    public ResponseEntity<String> deleteSchedule(@PathVariable Long id, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        busService.deleteSchedule(id);
        return ResponseEntity.ok("Schedule deleted successfully");
    }
}
