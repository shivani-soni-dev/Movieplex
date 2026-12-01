package com.shivani.movieplex.cinema.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CinemaResponseDto {

    private String name;

    private String address;

    private String city;

    private String state;

    private Boolean active;
}
