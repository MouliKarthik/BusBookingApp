package com.busgo.api.controllers;

import com.busgo.api.dtos.request.CreateBookingRequest;
import com.busgo.api.dtos.response.BookingResponse;
import com.busgo.api.models.User;
import com.busgo.api.models.UserRole;
import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.services.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "Endpoints for booking tickets, view booking history, and cancel tickets")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a ticket booking", description = "Books specified seat numbers for a travel schedule")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request, HttpServletRequest servletRequest) {
        User currentUser = (User) servletRequest.getAttribute("currentUser");
        BookingResponse response = bookingService.createBooking(currentUser, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    @Operation(summary = "Get my booking history", description = "Retrieves all bookings made by the current user")
    public ResponseEntity<List<BookingResponse>> getMyBookings(HttpServletRequest servletRequest) {
        User currentUser = (User) servletRequest.getAttribute("currentUser");
        List<BookingResponse> response = bookingService.getBookingsByUser(currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all system bookings (Admin Only)", description = "Retrieves a comprehensive list of all bookings in the system")
    public ResponseEntity<List<BookingResponse>> getAllBookings(HttpServletRequest servletRequest) {
        User currentUser = (User) servletRequest.getAttribute("currentUser");
        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new BadRequestException("Access denied: Admin role required");
        }
        List<BookingResponse> response = bookingService.getAllBookings();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a booking", description = "Cancels a confirmed booking and releases seats")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long id, HttpServletRequest servletRequest) {
        User currentUser = (User) servletRequest.getAttribute("currentUser");
        BookingResponse response = bookingService.cancelBooking(currentUser, id);
        return ResponseEntity.ok(response);
    }
}
