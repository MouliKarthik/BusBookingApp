package com.busgo.api.services.impl;

import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.common.exception.ResourceNotFoundException;
import com.busgo.api.common.exception.SeatAlreadyBookedException;
import com.busgo.api.dtos.request.CreateBookingRequest;
import com.busgo.api.dtos.response.BookingResponse;
import com.busgo.api.models.*;
import com.busgo.api.repositories.BookingRepository;
import com.busgo.api.repositories.ScheduleRepository;
import com.busgo.api.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final ScheduleRepository scheduleRepository;

    @Override
    @Transactional
    public BookingResponse createBooking(User user, CreateBookingRequest request) {
        Schedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + request.getScheduleId()));

        int totalSeats = schedule.getBus().getTotalSeats();
        List<Integer> requestedSeats = request.getSeatNumbers();

        for (int seat : requestedSeats) {
            if (seat < 1 || seat > totalSeats) {
                throw new BadRequestException("Seat number " + seat + " is invalid for bus with total seats " + totalSeats);
            }
        }

        List<Integer> bookedSeats = bookingRepository.findBookedSeatsForSchedule(schedule.getId());
        List<Integer> conflictingSeats = new ArrayList<>();
        for (int seat : requestedSeats) {
            if (bookedSeats.contains(seat)) {
                conflictingSeats.add(seat);
            }
        }

        if (!conflictingSeats.isEmpty()) {
            throw new SeatAlreadyBookedException("Seats " + conflictingSeats + " are already booked", conflictingSeats);
        }

        BigDecimal numSeats = BigDecimal.valueOf(requestedSeats.size());
        BigDecimal totalAmount = schedule.getPrice().multiply(numSeats);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setSeatNumbers(requestedSeats);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking savedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUser(User user) {
        List<Booking> bookings = bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId());
        return bookings.stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(User user, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (!booking.getUser().getId().equals(user.getId()) && !user.getRole().equals(UserRole.ADMIN)) {
            throw new BadRequestException("You do not have permission to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.save(booking);
        return mapToBookingResponse(updatedBooking);
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setUserId(booking.getUser().getId());
        response.setUsername(booking.getUser().getUsername());
        response.setScheduleId(booking.getSchedule().getId());
        response.setSource(booking.getSchedule().getRoute().getSource());
        response.setDestination(booking.getSchedule().getRoute().getDestination());
        response.setBusNumber(booking.getSchedule().getBus().getBusNumber());
        response.setDepartureTime(booking.getSchedule().getDepartureTime());
        response.setArrivalTime(booking.getSchedule().getArrivalTime());
        response.setSeatNumbers(booking.getSeatNumbers());
        response.setTotalAmount(booking.getTotalAmount());
        response.setStatus(booking.getStatus().name());
        response.setBookingDate(booking.getBookingDate());
        return response;
    }
}
