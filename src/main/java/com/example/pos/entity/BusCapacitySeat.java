package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bus_capacity_seat", uniqueConstraints =
@UniqueConstraint(columnNames = {"capacity_id", "seat_number"}))
@Getter
@Setter
@NoArgsConstructor
public class BusCapacitySeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "capacity_id")
    private SeatCapacity capacity;

    @Column(name = "seat_number", nullable = false)
    private int seatNumber;
}
