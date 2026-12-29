
package com.shivani.movieplex.booking.repository;

import com.shivani.movieplex.booking.schema.BookingSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {

    List<BookingSeat> findByBooking_Id(Long bookingId);

    boolean existsByShowSeat_Id(Long showSeatId);
}
