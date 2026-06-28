package com.busgo.api.dtos.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookingResponse {
    private Long id;
    private Long userId;
    private String username;
    private Long scheduleId;
    private String source;
    private String destination;
    private String busNumber;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private List<Integer> seatNumbers;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime bookingDate;
}
