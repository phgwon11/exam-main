package com.example.pos.service;

import com.example.pos.dto.BusDto.*;
import com.example.pos.entity.*;
import com.example.pos.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final BusRouteRepository routes;
    private final BusRepository buses;
    private final SeatCapacityRepository capacities;
    private final CapacitySeatRepository capacitySeats;
    private final ReservationRepository reservations;

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");

    public ReservationService(BusRouteRepository routes, BusRepository buses,
                              SeatCapacityRepository capacities,
                              CapacitySeatRepository capacitySeats,
                              ReservationRepository reservations) {
        this.routes = routes;
        this.buses = buses;
        this.capacities = capacities;
        this.capacitySeats = capacitySeats;
        this.reservations = reservations;
    }

    public RouteResponse createRoute(RouteRequest request) {
        String code = request.routeCode().trim().toUpperCase();

        if (request.origin().trim().equalsIgnoreCase(request.destination().trim())) {
            throw bad("Origin and destination must be different");
        }
        if (routes.existsByRouteCode(code)) {
            throw conflict("Route code already exists");
        }
        if (request.farePerSeat().scale() > 2) {
            throw bad("Fare can have only two decimal places");
        }

        BusRoute route = new BusRoute();
        route.setRouteCode(code);
        route.setOrigin(request.origin().trim());
        route.setDestination(request.destination().trim());
        route.setFarePerSeat(request.farePerSeat().setScale(2));
        route.setActive(request.active());

        routes.save(route);
        return routeDto(route);
    }

    public BusResponse createBus(BusRequest request) {
        BusRoute route = routes.findById(request.routeId())
                .orElseThrow(() -> missing("Route not found"));

        if (!route.isActive()) {
            throw conflict("Route is inactive");
        }

        SeatCapacity capacity = capacities.findById(request.capacityId())
                .orElseThrow(() -> missing("Seat capacity not found"));

        String registrationNumber = request.registrationNumber().trim().toUpperCase();
        if (buses.existsByRegistrationNumberIgnoreCase(registrationNumber)) {
            throw conflict("Bus registration number already exists");
        }

        Bus bus = new Bus();
        bus.setRegistrationNumber(registrationNumber);
        bus.setRoute(route);
        bus.setCapacity(capacity);
        bus.setDepartureTime(request.departureTime());
        bus.setActive(request.active());

        buses.save(bus);
        return busDto(bus);
    }

    @Transactional(readOnly = true)
    public List<AvailableBus> available(Long routeId, LocalDate date) {
        if (routeId == null || routeId <= 0 || date == null) {
            throw bad("Valid routeId and date are required");
        }
        if (date.isBefore(today())) {
            throw bad("Past travel dates are not valid");
        }

        BusRoute route = routes.findById(routeId)
                .orElseThrow(() -> missing("Route not found"));

        if (!route.isActive()) {
            throw conflict("Route is inactive");
        }

        LocalDateTime now = LocalDateTime.now(ZONE);
        List<AvailableBus> result = new ArrayList<>();

        for (Bus bus : buses.findByRouteIdAndActiveTrue(routeId)) {
            if (date.equals(today()) &&
                    !LocalDateTime.of(date, bus.getDepartureTime()).isAfter(now.plusMinutes(10))) {
                continue;
            }

            List<Integer> allSeats = seatNumbers(bus);
            Set<Integer> occupiedSeats = occupied(bus.getId(), date, now);
            List<Integer> freeSeats = allSeats.stream()
                    .filter(number -> !occupiedSeats.contains(number))
                    .toList();

            result.add(new AvailableBus(
                    bus.getId(), bus.getRegistrationNumber(), routeDto(route),
                    bus.getDepartureTime(), date, route.getFarePerSeat(),
                    allSeats.size(), freeSeats.size(), freeSeats));
        }

        return result;
    }

    @Transactional
    public ReservationResponse reserve(ReservationRequest request) {
        if (request.travelDate().isBefore(today())) {
            throw bad("Past travel dates are not valid");
        }

        if (request.seatNumbers().stream().distinct().count() != request.seatNumbers().size()) {
            throw bad("Duplicate seat numbers are not valid");
        }

        Bus bus = buses.lockById(request.busId())
                .orElseThrow(() -> missing("Bus not found"));

        if (!bus.isActive() || !bus.getRoute().isActive()) {
            throw conflict("Bus or route is inactive");
        }

        LocalDateTime now = LocalDateTime.now(ZONE);
        LocalDateTime departure = LocalDateTime.of(request.travelDate(), bus.getDepartureTime());

        if (!departure.isAfter(now.plusMinutes(10))) {
            throw bad("Departure time must be at least 10 minutes away");
        }

        List<Integer> allSeats = seatNumbers(bus);
        if (request.seatNumbers().stream().anyMatch(number -> !allSeats.contains(number))) {
            throw bad("Invalid seat number");
        }

        Set<Integer> occupiedSeats = occupied(bus.getId(), request.travelDate(), now);
        if (request.seatNumbers().stream().anyMatch(occupiedSeats::contains)) {
            throw conflict("One or more seats are already reserved");
        }

        Passenger passenger = request.passenger();
        String mobile = passenger.mobileNumber().replaceAll("[\\s-]", "");

        if (!mobile.matches("^(0[0-9]{9}|\\+94[0-9]{9})$")) {
            throw bad("Enter a valid Sri Lankan mobile number");
        }
        if (mobile.startsWith("0")) {
            mobile = "+94" + mobile.substring(1);
        }

        Reservation reservation = new Reservation();
        reservation.setBus(bus);
        reservation.setTravelDate(request.travelDate());
        reservation.setCustomerFullName(passenger.fullName().trim());
        reservation.setCustomerPhoneNumber(mobile);
        reservation.setCustomerEmail(passenger.email() == null ? null : passenger.email().trim());
        reservation.setStatus(ReservationStatus.HELD);
        reservation.setReservedAt(now);
        reservation.setExpiresAt(now.plusMinutes(10));
        reservation.setFarePerSeat(bus.getRoute().getFarePerSeat());

        BigDecimal total = reservation.getFarePerSeat()
                .multiply(BigDecimal.valueOf(request.seatNumbers().size()))
                .setScale(2);
        reservation.setTotalAmount(total);

        for (Integer number : request.seatNumbers()) {
            ReservedSeat seat = new ReservedSeat();
            seat.setReservation(reservation);
            seat.setBusId(bus.getId());
            seat.setTravelDate(request.travelDate());
            seat.setSeatNumber(number);
            reservation.getSeats().add(seat);
        }

        reservations.saveAndFlush(reservation);
        return reservationDto(reservation);
    }

    @Transactional
    public ReservationResponse confirm(Long reservationId) {
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> missing("Reservation not found"));

        buses.lockById(reservation.getBus().getId())
                .orElseThrow(() -> missing("Bus not found"));

        LocalDateTime now = LocalDateTime.now(ZONE);

        if (reservation.getStatus() != ReservationStatus.HELD) {
            throw conflict("Reservation is not waiting for confirmation");
        }
        if (!now.isBefore(reservation.getExpiresAt())) {
            throw conflict("Reservation hold has expired");
        }

        Set<Integer> occupiedSeats = occupiedExcept(
                reservation.getBus().getId(), reservation.getTravelDate(), now, reservationId);

        boolean seatTaken = reservation.getSeats().stream()
                .anyMatch(seat -> occupiedSeats.contains(seat.getSeatNumber()));

        if (seatTaken) {
            throw conflict("One or more seats are no longer available");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setConfirmedAt(now);
        return reservationDto(reservation);
    }

    @Transactional(readOnly = true)
    public List<BusSummary> summary(LocalDate date) {
        if (date == null) {
            throw bad("Date is required");
        }

        LocalDateTime now = LocalDateTime.now(ZONE);
        List<BusSummary> result = new ArrayList<>();

        for (Bus bus : buses.findAll()) {
            int confirmedSeats = 0;
            int heldSeats = 0;
            int confirmedReservations = 0;
            BigDecimal amount = BigDecimal.ZERO;

            for (Reservation reservation :
                    reservations.findByBusIdAndTravelDate(bus.getId(), date)) {
                if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
                    confirmedSeats += reservation.getSeats().size();
                    confirmedReservations++;
                    amount = amount.add(reservation.getTotalAmount());
                } else if (reservation.getStatus() == ReservationStatus.HELD
                        && now.isBefore(reservation.getExpiresAt())) {
                    heldSeats += reservation.getSeats().size();
                }
            }

            int totalSeats = bus.getCapacity().getTotalSeats();
            int availableSeats = totalSeats - confirmedSeats - heldSeats;

            result.add(new BusSummary(
                    bus.getId(), bus.getRegistrationNumber(),
                    bus.getRoute().getId(), bus.getRoute().getRouteCode(),
                    bus.getDepartureTime(), date, totalSeats,
                    confirmedReservations, confirmedSeats, heldSeats,
                    availableSeats, amount.setScale(2)));
        }

        return result;
    }

    private LocalDate today() {
        return LocalDate.now(ZONE);
    }

    private List<Integer> seatNumbers(Bus bus) {
        return capacitySeats.findByCapacityIdOrderBySeatNumber(bus.getCapacity().getId())
                .stream()
                .map(BusCapacitySeat::getSeatNumber)
                .toList();
    }

    private Set<Integer> occupied(Long busId, LocalDate date, LocalDateTime now) {
        return getOccupied(busId, date, now, null);
    }

    private Set<Integer> occupiedExcept(Long busId, LocalDate date,
                                        LocalDateTime now, Long reservationId) {
        return getOccupied(busId, date, now, reservationId);
    }

    private Set<Integer> getOccupied(Long busId, LocalDate date,
                                     LocalDateTime now, Long excludeId) {
        return reservations.findEffective(busId, date, now).stream()
                .filter(reservation -> excludeId == null ||
                        !reservation.getId().equals(excludeId))
                .flatMap(reservation -> reservation.getSeats().stream())
                .map(ReservedSeat::getSeatNumber)
                .collect(Collectors.toSet());
    }

    private RouteResponse routeDto(BusRoute route) {
        return new RouteResponse(route.getId(), route.getRouteCode(),
                route.getOrigin(), route.getDestination(),
                route.getFarePerSeat(), route.isActive());
    }

    private BusResponse busDto(Bus bus) {
        return new BusResponse(bus.getId(), bus.getRegistrationNumber(),
                bus.getRoute().getId(), bus.getRoute().getRouteCode(),
                bus.getCapacity().getId(), bus.getCapacity().getCapacityName(),
                bus.getCapacity().getTotalSeats(), bus.getDepartureTime(),
                bus.isActive(), seatNumbers(bus));
    }

    private ReservationResponse reservationDto(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(), reservation.getBus().getId(),
                reservation.getBus().getRegistrationNumber(),
                reservation.getTravelDate(),
                reservation.getSeats().stream()
                        .map(ReservedSeat::getSeatNumber).sorted().toList(),
                reservation.getCustomerFullName(),
                reservation.getCustomerPhoneNumber(),
                reservation.getCustomerEmail(),
                reservation.getStatus().name(),
                reservation.getFarePerSeat(), reservation.getTotalAmount(),
                reservation.getReservedAt(), reservation.getExpiresAt(),
                reservation.getConfirmedAt());
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private ResponseStatusException missing(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
