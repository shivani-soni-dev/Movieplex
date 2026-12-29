package com.shivani.movieplex.screen.dto;

import com.shivani.movieplex.cinema.schema.Cinema;
import com.shivani.movieplex.screen.Enum.ScreenType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class ScreenResponseDto {

    private String name;

    private Integer screenNumber;

    private Integer capacity;

    private ScreenType screenType;

    private Long id;

    private String cinemaName;

    private String city;

    private Boolean active;
}
