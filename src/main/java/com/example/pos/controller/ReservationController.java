package com.example.pos.controller;

import com.example.pos.dto.BusDto;
import com.example.pos.service.ReservationService;
import com.example.pos.network.ApiResponseWrapper;
import com.example.pos.network.NetworkUtils;
import com.example.pos.network.ResponseData;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService s) {
        service = s;
    }

    @PostMapping("/routes")
    public ResponseEntity<ApiResponseWrapper<BusDto.RouteResponse>> route(@Valid @RequestBody BusDto.RouteRequest q) {
        return ResponseEntity.status(201).body(new ApiResponseWrapper<>(service.createRoute(q), new ApiResponseWrapper.ApiStatus("201", "Route created successfully")));
    }

    @PostMapping("/buses")
    public ResponseEntity<ApiResponseWrapper<BusDto.BusResponse>> bus(@Valid @RequestBody BusDto.BusRequest q) {
        return ResponseEntity.status(201).body(new ApiResponseWrapper<>(service.createBus(q), new ApiResponseWrapper.ApiStatus("201", "Bus created successfully")));
    }

    @GetMapping("/seats/available")
    public ResponseEntity<ApiResponseWrapper<List<BusDto.AvailableBus>>> available(@RequestParam Long routeId, @RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate date) {
        return NetworkUtils.wrap(ResponseData.success(service.available(routeId, date), "Available buses successfully"));
    }

    @PostMapping("/reservations")
    public ResponseEntity<ApiResponseWrapper<BusDto.ReservationResponse>> reserve(@Valid @RequestBody BusDto.ReservationRequest q) {
        return ResponseEntity.status(201).body(new ApiResponseWrapper<>(service.reserve(q), new ApiResponseWrapper.ApiStatus("201", "Seats held for 10 minutes")));
    }

    @PostMapping("/reservations/{reservationId}/confirm")
    public ResponseEntity<ApiResponseWrapper<BusDto.ReservationResponse>> confirm(@PathVariable Long reservationId) {
        return NetworkUtils.wrap(ResponseData.success(service.confirm(reservationId), "Reservation  successfully"));
    }

    @GetMapping("/reports/bus-summary")
    public ResponseEntity<ApiResponseWrapper<List<BusDto.BusSummary>>> summary(@RequestParam @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate date) {
        return NetworkUtils.wrap(ResponseData.success(service.summary(date), "Daily bus summary successfully"));
    }
}