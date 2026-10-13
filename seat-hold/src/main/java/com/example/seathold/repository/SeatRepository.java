package com.example.seathold.repository;

import com.example.seathold.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByEventId(Long eventId);

    List<Seat> findByIdIn(List<Long> seatIds);

    @Query(value = "SELECT s.* FROM seats s WHERE s.event_id = :eventId " +
           "AND (s.status = 'AVAILABLE' " +
           "OR (s.status = 'HELD' AND s.id IN " +
           "  (SELECT s2.id FROM seats s2 JOIN holds h ON s2.hold_id = h.id " +
           "   WHERE s2.event_id = :eventId AND h.expires_at < :now)))", nativeQuery = true)
    List<Seat> findAvailableAndExpiredSeats(@Param("eventId") Long eventId, @Param("now") Instant now);

    @Query(value = "SELECT s.* FROM seats s WHERE s.id IN (:seatIds) ORDER BY s.id FOR UPDATE", nativeQuery = true)
    List<Seat> findByIdInWithLock(@Param("seatIds") List<Long> seatIds);
}




