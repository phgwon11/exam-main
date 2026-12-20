package com.example.pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name="bus_route") @Getter
@Setter
@NoArgsConstructor
public class BusRoute {

    @Id
    @GeneratedValue (strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true,length = 20)
    private String routeCode;

    @Column(nullable = false,length =100)
    private String origin;

    @Column(nullable = false, length = 100)
    private String destination;

    @Column(nullable = false,precision = 12,scale =2)
    private BigDecimal farePerSeat;

    @Column(nullable = false)
    private boolean active;
}
