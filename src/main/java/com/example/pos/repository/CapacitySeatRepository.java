package com.example.pos.repository;

import com.example.pos.entity.BusCapacitySeat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CapacitySeatRepository extends
        JpaRepository<BusCapacitySeat,Long> { List<BusCapacitySeat> findByCapacityIdOrderBySeatNumber(Long capacityId); }
