
package com.shivani.movieplex.showtime.repository;

import com.shivani.movieplex.seat.schema.SeatType;
import com.shivani.movieplex.showtime.schema.ShowTimeSeatPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShowTimeSeatPriceRepository
        extends JpaRepository<ShowTimeSeatPrice, Long> {

    List<ShowTimeSeatPrice> findByShowTime_Id(Long showTimeId);

    Optional<ShowTimeSeatPrice> findByShowTime_IdAndSeatType(
            Long showTimeId, SeatType seatType
    );
}
