package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "seat_capacity")
@Getter
@Setter
@NoArgsConstructor
public class SeatCapacity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "capacity_name", nullable = false, unique = true)
    private String capacityName;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;
}
