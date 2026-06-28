package com.busgo.api.services;

import com.busgo.api.dtos.request.BusRequest;
import com.busgo.api.dtos.request.RouteRequest;
import com.busgo.api.dtos.request.ScheduleRequest;
import com.busgo.api.dtos.response.ScheduleResponse;
import com.busgo.api.models.Bus;
import com.busgo.api.models.Route;
import com.busgo.api.models.Schedule;

import java.util.List;

public interface BusService {
    Bus createBus(BusRequest request);
    List<Bus> getAllBuses();
    Bus getBusById(Long id);
    void deleteBus(Long id);

    Route createRoute(RouteRequest request);
    List<Route> getAllRoutes();
    Route getRouteById(Long id);
    void deleteRoute(Long id);

    ScheduleResponse createSchedule(ScheduleRequest request);
    List<ScheduleResponse> getAllSchedules();
    ScheduleResponse getScheduleById(Long id);
    List<ScheduleResponse> searchSchedules(String source, String destination, String dateStr);
    void deleteSchedule(Long id);
    ScheduleResponse mapToScheduleResponse(Schedule schedule);
}
