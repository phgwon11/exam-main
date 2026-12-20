
package com.example.pos.config;

import com.example.pos.entity.BusCapacitySeat;
import com.example.pos.entity.SeatCapacity;
import com.example.pos.repository.CapacitySeatRepository;
import com.example.pos.repository.SeatCapacityRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CapacitySeedConfig {

    @Bean
    CommandLineRunner seedCapacities(
            SeatCapacityRepository capacityRepository,
            CapacitySeatRepository seatRepository) {

        return args -> {

            int[] seatCounts = {32, 40, 49};

            for (int total : seatCounts) {

                String name = total + "-seat layout";

                SeatCapacity capacity =
                        capacityRepository.findByCapacityName(name)
                                .orElse(null);

                if (capacity == null) {

                    capacity = new SeatCapacity();

                    capacity.setCapacityName(name);
                    capacity.setTotalSeats(total);

                    capacity = capacityRepository.save(capacity);
                }

                if (seatRepository
                        .findByCapacityIdOrderBySeatNumber(capacity.getId())
                        .isEmpty()) {

                    for (int number = 1; number <= total; number++) {

                        BusCapacitySeat seat = new BusCapacitySeat();

                        seat.setCapacity(capacity);
                        seat.setSeatNumber(number);

                        seatRepository.save(seat);
                    }
                }
            }
        };
    }
}
