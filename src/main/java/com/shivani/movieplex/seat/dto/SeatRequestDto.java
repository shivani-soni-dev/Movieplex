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
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class SeatRequestDto {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer seatNumber;

    @NotNull
    @Column(nullable = false)
    private SeatType seatType;

    @NotNull
    @Column(nullable = false)
    private Long screenId;

    @NotNull
    @Column(nullable = false)
    private Boolean booked=false;
}
