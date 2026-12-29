package com.shivani.movieplex.showtime.schema;


import com.shivani.movieplex.common.entity.BaseEntity;
import com.shivani.movieplex.movie.schema.Movie;
import com.shivani.movieplex.screen.schema.Screen;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "showtimes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ShowTime extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    private LocalDate showDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private BigDecimal ticketPrice;
}