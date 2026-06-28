package com.busgo.api.services;

import com.busgo.api.dtos.request.CreateBookingRequest;
import com.busgo.api.dtos.response.BookingResponse;
import com.busgo.api.models.User;

import java.util.List;

public interface BookingService {
    BookingResponse createBooking(User user, CreateBookingRequest request);
    List<BookingResponse> getBookingsByUser(User user);
    List<BookingResponse> getAllBookings();
    BookingResponse cancelBooking(User user, Long bookingId);
}
