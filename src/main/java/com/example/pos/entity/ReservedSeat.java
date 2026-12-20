package com.example.pos.entity;
import jakarta.persistence.*; import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name="reserved_seat",uniqueConstraints=
@UniqueConstraint(columnNames={"reservation_id","seat_number"}),indexes=
@Index(columnList="bus_id,travel_date,seat_number"))
@Getter
@Setter
@NoArgsConstructor

public class ReservedSeat {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) 
    @JoinColumn(name="reservation_id") 
    
    private Reservation reservation; 
    @Column(name="bus_id",nullable=false) 
    
    private Long busId; 
    @Column(name="travel_date",nullable=false) 
    
    private LocalDate travelDate;
    @Column(name="seat_number",nullable=false) 
    
    private int seatNumber;
}


