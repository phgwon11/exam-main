
package com.example.pos.repository;

import com.example.pos.entity.SeatCapacity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeatCapacityRepository
        extends JpaRepository<SeatCapacity, Long> {

    Optional<SeatCapacity> findByCapacityName(String capacityName);
}
