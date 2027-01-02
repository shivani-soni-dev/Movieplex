
package com.shivani.movieplex.showseat.repository;

import com.shivani.movieplex.showseat.schema.ShowSeat;
import com.shivani.movieplex.seat.schema.Seat;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowTime_Id(Long showTimeId);

    boolean existsByShowTime_IdAndSeat_Id(
            Long showTimeId,
            Long seatId
    );

    // Find physical seats not yet initialized for a showtime
    @Query("""
        SELECT s
        FROM Seat s
        WHERE s.screen.id = :screenId
        AND NOT EXISTS (
            SELECT ss.id
            FROM ShowSeat ss
            WHERE ss.showTime.id = :showTimeId
            AND ss.seat.id = s.id
        )
        ORDER BY s.rowLabel, s.seatNumber
        """)
    List<Seat> findMissingSeats(
            @Param("showTimeId") Long showTimeId,
            @Param("screenId") Long screenId
    );

    // Lock selected seats during booking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss
        FROM ShowSeat ss
        WHERE ss.id IN :showSeatIds
        AND ss.showTime.id = :showTimeId
        ORDER BY ss.id
        """)
    List<ShowSeat> findSeatsForUpdate(
            @Param("showSeatIds") List<Long> showSeatIds,
            @Param("showTimeId") Long showTimeId
    );
}
