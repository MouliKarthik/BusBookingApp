package com.busgo.api.common;

import com.busgo.api.models.*;
import com.busgo.api.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;

    @Override
    public void run(String... args) throws Exception {
        seedUsers();
        seedBusesRoutesAndSchedules();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            // Seed Admin
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@busbooking.com");
            admin.setPassword(HashUtil.hashPassword("admin123"));
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);

            // Seed Customer
            User customer = new User();
            customer.setUsername("customer");
            customer.setEmail("customer@busbooking.com");
            customer.setPassword(HashUtil.hashPassword("customer123"));
            customer.setRole(UserRole.CUSTOMER);
            userRepository.save(customer);

            System.out.println("Seeded admin and customer users.");
        }
    }

    private void seedBusesRoutesAndSchedules() {
        if (busRepository.count() == 0 && routeRepository.count() == 0) {
            // Create Buses
            Bus bus1 = busRepository.save(new Bus(null, "BUS-AC01", BusType.AC_SEATER, 40, null, null));
            Bus bus2 = busRepository.save(new Bus(null, "BUS-SL01", BusType.AC_SLEEPER, 30, null, null));
            Bus bus3 = busRepository.save(new Bus(null, "BUS-NC01", BusType.NON_AC_SEATER, 40, null, null));
            Bus bus4 = busRepository.save(new Bus(null, "BUS-NS01", BusType.NON_AC_SLEEPER, 30, null, null));

            // Create Routes
            Route route1 = routeRepository.save(new Route(null, "New York", "Boston", 350.0, 4.5, null, null));
            Route route2 = routeRepository.save(new Route(null, "Boston", "New York", 350.0, 4.5, null, null));
            Route route3 = routeRepository.save(new Route(null, "Los Angeles", "San Francisco", 615.0, 6.0, null, null));
            Route route4 = routeRepository.save(new Route(null, "San Francisco", "Los Angeles", 615.0, 6.0, null, null));
            Route route5 = routeRepository.save(new Route(null, "Chicago", "Detroit", 450.0, 5.0, null, null));

            System.out.println("Seeded buses and routes.");

            // Create Schedules for today, tomorrow, and the day after
            LocalDate today = LocalDate.now();
            List<Route> routes = List.of(route1, route2, route3, route4, route5);
            List<Bus> buses = List.of(bus1, bus2, bus3, bus4);

            int scheduleCount = 0;
            for (int dayOffset = 0; dayOffset <= 5; dayOffset++) {
                LocalDate date = today.plusDays(dayOffset);

                // Morning schedule (8:00 AM)
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(0), // AC Seater
                        routes.get(0), // NY -> Boston
                        LocalDateTime.of(date, LocalTime.of(8, 0)),
                        LocalDateTime.of(date, LocalTime.of(12, 30)),
                        new BigDecimal("29.99"),
                        null, null
                ));

                // Afternoon schedule (2:00 PM)
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(2), // Non-AC Seater
                        routes.get(0), // NY -> Boston
                        LocalDateTime.of(date, LocalTime.of(14, 0)),
                        LocalDateTime.of(date, LocalTime.of(18, 30)),
                        new BigDecimal("19.99"),
                        null, null
                ));

                // Night schedule (10:00 PM - Sleeper)
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(1), // AC Sleeper
                        routes.get(0), // NY -> Boston
                        LocalDateTime.of(date, LocalTime.of(22, 0)),
                        LocalDateTime.of(date, LocalTime.of(2, 30)).plusDays(1),
                        new BigDecimal("49.99"),
                        null, null
                ));

                // Returning Route (Boston -> NY) - Morning
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(0),
                        routes.get(1),
                        LocalDateTime.of(date, LocalTime.of(9, 0)),
                        LocalDateTime.of(date, LocalTime.of(13, 30)),
                        new BigDecimal("29.99"),
                        null, null
                ));

                // LA -> SF schedules (Morning and Night)
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(0), // AC Seater
                        routes.get(2),
                        LocalDateTime.of(date, LocalTime.of(7, 30)),
                        LocalDateTime.of(date, LocalTime.of(13, 30)),
                        new BigDecimal("44.99"),
                        null, null
                ));

                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(1), // AC Sleeper
                        routes.get(2),
                        LocalDateTime.of(date, LocalTime.of(21, 30)),
                        LocalDateTime.of(date, LocalTime.of(3, 30)).plusDays(1),
                        new BigDecimal("69.99"),
                        null, null
                ));

                // SF -> LA schedule - Evening
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(3), // Non-AC Sleeper
                        routes.get(3),
                        LocalDateTime.of(date, LocalTime.of(18, 0)),
                        LocalDateTime.of(date, LocalTime.of(0, 0)).plusDays(1),
                        new BigDecimal("39.99"),
                        null, null
                ));

                // Chicago -> Detroit - Afternoon
                scheduleRepository.save(new Schedule(
                        null,
                        buses.get(2),
                        routes.get(4),
                        LocalDateTime.of(date, LocalTime.of(15, 0)),
                        LocalDateTime.of(date, LocalTime.of(20, 0)),
                        new BigDecimal("24.99"),
                        null, null
                ));

                scheduleCount += 8;
            }
            System.out.println("Seeded " + scheduleCount + " schedules across multiple days.");
        }
    }
}
