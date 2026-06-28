package com.busgo.api.dtos.response;

import com.busgo.api.models.Bus;
import com.busgo.api.models.Route;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScheduleResponse {
    private Long id;
    private Bus bus;
    private Route route;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;
    private Integer availableSeatsCount;
    private List<Integer> bookedSeats;
}
