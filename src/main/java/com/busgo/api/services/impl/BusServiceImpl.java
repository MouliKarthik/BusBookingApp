package com.busgo.api.services.impl;

import com.busgo.api.common.exception.BadRequestException;
import com.busgo.api.common.exception.ResourceNotFoundException;
import com.busgo.api.dtos.request.BusRequest;
import com.busgo.api.dtos.request.RouteRequest;
import com.busgo.api.dtos.request.ScheduleRequest;
import com.busgo.api.dtos.response.ScheduleResponse;
import com.busgo.api.models.*;
import com.busgo.api.repositories.BookingRepository;
import com.busgo.api.repositories.BusRepository;
import com.busgo.api.repositories.RouteRepository;
import com.busgo.api.repositories.ScheduleRepository;
import com.busgo.api.services.BusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BusServiceImpl implements BusService {

    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Bus createBus(BusRequest request) {
        if (busRepository.existsByBusNumber(request.getBusNumber())) {
            throw new BadRequestException("Bus with number " + request.getBusNumber() + " already exists");
        }
        BusType busType;
        try {
            busType = BusType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid bus type. Valid values: AC_SEATER, NON_AC_SEATER, AC_SLEEPER, NON_AC_SLEEPER");
        }

        Bus bus = new Bus();
        bus.setBusNumber(request.getBusNumber());
        bus.setType(busType);
        bus.setTotalSeats(request.getTotalSeats());
        return busRepository.save(bus);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bus not found with id: " + id));
    }

    @Override
    @Transactional
    public void deleteBus(Long id) {
        if (!busRepository.existsById(id)) {
            throw new ResourceNotFoundException("Bus not found with id: " + id);
        }
        if (!scheduleRepository.findByBusId(id).isEmpty()) {
            throw new BadRequestException("Cannot delete bus because it is linked to schedules");
        }
        busRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Route createRoute(RouteRequest request) {
        if (routeRepository.existsBySourceAndDestination(request.getSource(), request.getDestination())) {
            throw new BadRequestException("Route from " + request.getSource() + " to " + request.getDestination() + " already exists");
        }
        Route route = new Route();
        route.setSource(request.getSource());
        route.setDestination(request.getDestination());
        route.setDistanceKm(request.getDistanceKm());
        route.setDurationHours(request.getDurationHours());
        return routeRepository.save(route);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found with id: " + id));
    }

    @Override
    @Transactional
    public void deleteRoute(Long id) {
        if (!routeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Route not found with id: " + id);
        }
        if (!scheduleRepository.findByRouteId(id).isEmpty()) {
            throw new BadRequestException("Cannot delete route because it is linked to schedules");
        }
        routeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ScheduleResponse createSchedule(ScheduleRequest request) {
        Bus bus = getBusById(request.getBusId());
        Route route = getRouteById(request.getRouteId());

        if (request.getDepartureTime().isAfter(request.getArrivalTime())) {
            throw new BadRequestException("Departure time cannot be after arrival time");
        }

        Schedule schedule = new Schedule();
        schedule.setBus(bus);
        schedule.setRoute(route);
        schedule.setDepartureTime(request.getDepartureTime());
        schedule.setArrivalTime(request.getArrivalTime());
        schedule.setPrice(request.getPrice());

        Schedule savedSchedule = scheduleRepository.save(schedule);
        return mapToScheduleResponse(savedSchedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleResponse> getAllSchedules() {
        return scheduleRepository.findAll().stream()
                .map(this::mapToScheduleResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ScheduleResponse getScheduleById(Long id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found with id: " + id));
        return mapToScheduleResponse(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleResponse> searchSchedules(String source, String destination, String dateStr) {
        LocalDate localDate;
        try {
            localDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            throw new BadRequestException("Invalid date format. Expected yyyy-MM-dd");
        }

        LocalDateTime startTime = localDate.atStartOfDay();
        LocalDateTime endTime = localDate.atTime(LocalTime.MAX);

        List<Schedule> schedules = scheduleRepository.findSchedulesByRouteAndDate(source, destination, startTime, endTime);
        return schedules.stream()
                .map(this::mapToScheduleResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteSchedule(Long id) {
        if (!scheduleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Schedule not found with id: " + id);
        }
        if (!bookingRepository.findByScheduleIdAndStatus(id, BookingStatus.CONFIRMED).isEmpty()) {
            throw new BadRequestException("Cannot delete schedule because there are active confirmed bookings");
        }
        scheduleRepository.deleteById(id);
    }

    @Override
    public ScheduleResponse mapToScheduleResponse(Schedule schedule) {
        List<Integer> bookedSeats = bookingRepository.findBookedSeatsForSchedule(schedule.getId());
        ScheduleResponse response = new ScheduleResponse();
        response.setId(schedule.getId());
        response.setBus(schedule.getBus());
        response.setRoute(schedule.getRoute());
        response.setDepartureTime(schedule.getDepartureTime());
        response.setArrivalTime(schedule.getArrivalTime());
        response.setPrice(schedule.getPrice());
        response.setBookedSeats(bookedSeats);
        response.setAvailableSeatsCount(schedule.getBus().getTotalSeats() - bookedSeats.size());
        return response;
    }
}
