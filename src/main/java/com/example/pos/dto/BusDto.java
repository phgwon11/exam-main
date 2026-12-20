package com.example.pos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public class BusDto {

    public record RouteRequest(
            @NotBlank String routeCode,
            @NotBlank String origin,
            @NotBlank String destination,
            @NotNull @DecimalMin("0.01") BigDecimal farePerSeat,
            @NotNull Boolean active) {}

    public record RouteResponse(
            Long routeId,
            String routeCode,
            String origin,
            String destination,
            BigDecimal farePerSeat,
            boolean active) {}

    public record BusRequest(
            @NotBlank String registrationNumber,
            @NotNull @Positive Long routeId,
            @NotNull @Positive Long capacityId,
            @NotNull LocalTime departureTime,
            @NotNull Boolean active) {}

    public record BusResponse(
            Long busId,
            String registrationNumber,
            Long routeId,
            String routeCode,
            Long capacityId,
            String capacityName,
            int totalSeatCount,
            LocalTime departureTime,
            boolean active,
            List<Integer> standardSeatNumbers) {}

    public record AvailableBus(
            Long busId,
            String registrationNumber,
            RouteResponse route,
            LocalTime departureTime,
            LocalDate travelDate,
            BigDecimal farePerSeat,
            int totalSeatCount,
            int availableSeatCount,
            List<Integer> availableSeatNumbers) {}

    public record Passenger(
            @NotBlank String fullName,
            @NotBlank String mobileNumber,
            @Email String email) {}

    public record ReservationRequest(
            @NotNull @Positive Long busId,
            @NotNull LocalDate travelDate,
            @NotEmpty List<@NotNull @Positive Integer> seatNumbers,
            @NotNull @Valid Passenger passenger) {}

    public record ReservationResponse(
            Long reservationId,
            Long busId,
            String registrationNumber,
            LocalDate travelDate,
            List<Integer> seatNumbers,
            String passengerFullName,
            String passengerMobileNumber,
            String passengerEmail,
            String status,
            BigDecimal farePerSeat,
            BigDecimal totalAmount,
            LocalDateTime reservedAt,
            LocalDateTime expiresAt,
            LocalDateTime confirmedAt) {}

    public record BusSummary(
            Long busId,
            String registrationNumber,
            Long routeId,
            String routeCode,
            LocalTime departureTime,
            LocalDate date,
            int totalSeatCount,
            int confirmedReservationCount,
            int confirmedSeatCount,
            int heldSeatCount,
            int availableSeatCount,
            BigDecimal confirmedBookingAmount) {}
}