package com.shivani.movieplex.movie.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovieResponseDto {

    private Long id;

    @Column(columnDefinition = "Text")
    private String title;

    @Column(columnDefinition = "Text")
    private String description;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    private Double rating;

    @Column(columnDefinition = "Text")
    private String language;

    @Column(columnDefinition = "Text")
    private String genre;

    @Column(columnDefinition = "Text")
    private String certification;

    private Boolean trending;

    private LocalDate releaseDate;

    private Integer DurationMinutes;

    private String posterUrl;



}
