package com.shivani.movieplex.seat.repository;

import com.shivani.movieplex.seat.schema.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository< Seat,Long> {

    List<Seat> findByScreen_IdOrderByRowLabelAscSeatNumberAsc(Long screenId);
}
