package com.busgo.api.repositories;

import com.busgo.api.models.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.route.source = :source AND s.route.destination = :destination " +
           "AND s.departureTime >= :startTime AND s.departureTime <= :endTime")
    List<Schedule> findSchedulesByRouteAndDate(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    List<Schedule> findByBusId(Long busId);
    List<Schedule> findByRouteId(Long routeId);
}
