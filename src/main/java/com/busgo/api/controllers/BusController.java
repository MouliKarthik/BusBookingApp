package com.busgo.api.controllers;

import com.busgo.api.dtos.request.BusRequest;
import com.busgo.api.models.Bus;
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
@RequestMapping("/api/buses")
@RequiredArgsConstructor
@Tag(name = "Bus Fleet Management", description = "Endpoints for administering physical buses")
public class BusController {

    private final BusService busService;

    private void checkAdmin(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Access denied: Admin role required");
        }
    }

    @PostMapping
    @Operation(summary = "Create a bus (Admin Only)", description = "Adds a physical bus to the fleet")
    public ResponseEntity<Bus> createBus(@Valid @RequestBody BusRequest request, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        Bus bus = busService.createBus(request);
        return ResponseEntity.ok(bus);
    }

    @GetMapping
    @Operation(summary = "Get all buses", description = "Retrieves a list of all buses in the fleet")
    public ResponseEntity<List<Bus>> getAllBuses() {
        return ResponseEntity.ok(busService.getAllBuses());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bus by ID", description = "Retrieves details of a single bus")
    public ResponseEntity<Bus> getBusById(@PathVariable Long id) {
        return ResponseEntity.ok(busService.getBusById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete bus by ID (Admin Only)", description = "Removes a bus from the fleet")
    public ResponseEntity<String> deleteBus(@PathVariable Long id, HttpServletRequest servletRequest) {
        checkAdmin(servletRequest);
        busService.deleteBus(id);
        return ResponseEntity.ok("Bus deleted successfully");
    }
}
