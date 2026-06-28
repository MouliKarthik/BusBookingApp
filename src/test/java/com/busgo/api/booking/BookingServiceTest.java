package com.busgo.api.booking;

import com.busgo.api.models.*;
import com.busgo.api.repositories.BookingRepository;
import com.busgo.api.repositories.ScheduleRepository;
import com.busgo.api.services.impl.BookingServiceImpl;
import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.common.exception.SeatAlreadyBookedException;
import com.busgo.api.dtos.request.CreateBookingRequest;
import com.busgo.api.dtos.response.BookingResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User user;
    private Bus bus;
    private Route route;
    private Schedule schedule;

    @BeforeEach
    public void setUp() {
        user = new User(1L, "customer", "customer@email.com", "hash", UserRole.CUSTOMER, null, null);
        bus = new Bus(1L, "BUS-001", BusType.AC_SEATER, 40, null, null);
        route = new Route(1L, "City A", "City B", 100.0, 2.0, null, null);
        schedule = new Schedule(1L, bus, route, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), new BigDecimal("10.00"), null, null);
    }

    @Test
    public void testCreateBooking_Success() {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setScheduleId(1L);
        request.setSeatNumbers(Arrays.asList(1, 2));

        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setSeatNumbers(request.getSeatNumbers());
        booking.setTotalAmount(new BigDecimal("20.00"));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
        when(bookingRepository.findBookedSeatsForSchedule(1L)).thenReturn(Collections.emptyList());
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.createBooking(user, request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(user.getId(), response.getUserId());
        assertEquals(schedule.getId(), response.getScheduleId());
        assertEquals(2, response.getSeatNumbers().size());
        assertEquals(new BigDecimal("20.00"), response.getTotalAmount());
        assertEquals("CONFIRMED", response.getStatus());

        verify(bookingRepository, times(1)).save(any(Booking.class));
    }

    @Test
    public void testCreateBooking_SeatAlreadyBooked() {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setScheduleId(1L);
        request.setSeatNumbers(Arrays.asList(5, 6));

        when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
        when(bookingRepository.findBookedSeatsForSchedule(1L)).thenReturn(Arrays.asList(5, 10));

        assertThrows(SeatAlreadyBookedException.class, () -> {
            bookingService.createBooking(user, request);
        });

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    public void testCreateBooking_InvalidSeatBounds() {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setScheduleId(1L);
        request.setSeatNumbers(Arrays.asList(0, 41));

        when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));

        assertThrows(BadRequestException.class, () -> {
            bookingService.createBooking(user, request);
        });

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    public void testCancelBooking_Success() {
        Booking booking = new Booking();
        booking.setId(10L);
        booking.setUser(user);
        booking.setSchedule(schedule);
        booking.setSeatNumbers(Arrays.asList(1, 2));
        booking.setTotalAmount(new BigDecimal("20.00"));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.cancelBooking(user, 10L);

        assertNotNull(response);
        assertEquals("CANCELLED", response.getStatus());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }
}
