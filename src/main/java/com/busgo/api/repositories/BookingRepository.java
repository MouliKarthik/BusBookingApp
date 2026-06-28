package com.busgo.api.repositories;

import com.busgo.api.models.Booking;
import com.busgo.api.models.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    List<Booking> findByScheduleIdAndStatus(Long scheduleId, BookingStatus status);

    @Query("SELECT s FROM Booking b JOIN b.seatNumbers s WHERE b.schedule.id = :scheduleId AND b.status = com.busgo.api.models.BookingStatus.CONFIRMED")
    List<Integer> findBookedSeatsForSchedule(@Param("scheduleId") Long scheduleId);
}
