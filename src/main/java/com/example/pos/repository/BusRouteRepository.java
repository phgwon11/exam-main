package com.example.pos.repository;

import com.example.pos.entity.BusRoute;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusRouteRepository extends JpaRepository<BusRoute, Long> {
    boolean existsByRouteCode(String routeCode);
}
