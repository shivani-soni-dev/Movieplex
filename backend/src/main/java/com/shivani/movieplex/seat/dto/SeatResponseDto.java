package com.shivani.movieplex.seat.dto;


import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.seat.schema.SeatType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SeatResponseDto {

    private Long id;

    private String rowLabel;

    private Integer seatNumber;

    private SeatType seatType;

    private Long screenId;

    private String screenName;
}
