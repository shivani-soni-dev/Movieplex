package com.shivani.movieplex.showtime.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Builder
@Getter
@Setter
public class ShowTimeResponseDto {

    private Long id;

    private Long movieId;

    private String movieTitle;

    private Long screenId;

    private String screenName;

    private String cinemaName;

    private String cinemaCity;

    private LocalDate showDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private BigDecimal ticketPrice;
}
