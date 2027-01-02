
package com.shivani.movieplex.showtime.repository;

import com.shivani.movieplex.showtime.schema.ShowTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShowTimeRepository extends JpaRepository<ShowTime, Long> {

    List<ShowTime> findByScreen_IdAndShowDate(
            Long screenId, LocalDate showDate);

    List<ShowTime> findByMovie_IdAndShowDate(
            Long movieId, LocalDate showDate);

    List<ShowTime> findByScreen_Id(Long screenId);

    List<ShowTime> findByMovie_Id(Long movieId);

    List<ShowTime> findByScreen_Cinema_IdAndShowDate(
            Long cinemaId, LocalDate showDate);

    List<ShowTime> findByMovie_IdAndScreen_Cinema_IdAndShowDate(
            Long movieId, Long cinemaId, LocalDate showDate);

    List<ShowTime> findByShowDateBetween(
            LocalDate startDate, LocalDate endDate);

    List<ShowTime> findByScreen_IdAndShowDateAndDeletedAtIsNull(
            Long screenId,
            LocalDate showDate
    );
}
