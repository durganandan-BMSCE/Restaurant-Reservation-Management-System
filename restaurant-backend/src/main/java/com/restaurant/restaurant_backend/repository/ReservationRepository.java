package com.restaurant.restaurant_backend.repository;

import com.restaurant.restaurant_backend.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
        SELECT r FROM Reservation r
        WHERE r.diningTable.tableId = :tableId
          AND r.reservationDate = :date
          AND r.status IN ('CONFIRMED', 'CHECKED_IN')
          AND (:excludeId IS NULL OR r.reservationId <> :excludeId)
          AND (r.startTime < :endTime AND r.endTime > :startTime)
    """)
    List<Reservation> findOverlappingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeId") Long excludeId);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.diningTable.tableId = :tableId
          AND r.reservationDate >= :today
          AND r.status IN ('CONFIRMED', 'CHECKED_IN')
    """)
    boolean existsFutureReservationsForTable(@Param("tableId") Long tableId, @Param("today") LocalDate today);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.customer.customerId = :customerId
          AND r.reservationDate >= :today
          AND r.status IN ('CONFIRMED', 'CHECKED_IN')
    """)
    boolean existsFutureReservationsForCustomer(@Param("customerId") Long customerId, @Param("today") LocalDate today);
}