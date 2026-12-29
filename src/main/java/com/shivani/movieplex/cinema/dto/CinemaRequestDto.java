package com.shivani.movieplex.cinema.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CinemaRequestDto {

    @Column(nullable = false,length = 100)
    private String name;

    @Column(nullable = false,length = 100)
    private String address;

    @Column(nullable = false,length = 100)
    private String city;

    @Column(nullable = false,length = 100)
    private String state;

    @Column(nullable = false)
    private Boolean active;
}
