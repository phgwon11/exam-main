package com.example.pos.repository;

import com.example.pos.entity.Bus;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface BusRepository extends JpaRepository<Bus,Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bus FROM Bus bus WHERE bus.id = :id")
    Optional<Bus> lockById(@Param("id") Long id);

    List<Bus> findByRouteIdAndActiveTrue(Long routeId);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
}