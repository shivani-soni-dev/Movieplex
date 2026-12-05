package com.shivani.movieplex.seat.dto;


import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.seat.schema.SeatType;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SeatResponseDto {

    private String name;

    private Integer seatNumber;

    private SeatType seatType;

    private Long screenId;

    private Screen screen;

    private String screenName;

    private Boolean booked=false;

}
