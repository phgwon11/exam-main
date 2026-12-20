package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalTime;

@Entity
@Table(name = "bus", uniqueConstraints = @UniqueConstraint(columnNames = "registration_number"))
@Getter
@Setter
@NoArgsConstructor
public class Bus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", nullable = false, length = 30)
    private String registrationNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "route_id")
    private BusRoute route;

    @ManyToOne(optional = false)
    @JoinColumn(name = "capacity_id")
    private SeatCapacity capacity;

    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    @Column(nullable = false)
    private boolean active;
}
