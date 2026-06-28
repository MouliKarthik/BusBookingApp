package com.busgo.api.dtos.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RouteRequest {

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Destination is required")
    private String destination;

    @NotNull(message = "Distance in KM is required")
    @Min(value = 1, message = "Distance must be positive")
    private Double distanceKm;

    @NotNull(message = "Duration in hours is required")
    @Min(value = 0, message = "Duration must be positive")
    private Double durationHours;
}
