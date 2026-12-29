package com.shivani.movieplex.movie.schema;


import com.shivani.movieplex.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "movie")
public class Movie extends BaseEntity {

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

    @Column(columnDefinition = "Text")
    private String posterUrl; // Old field - temporary

    @Column(length = 500)
    private String posterKey; // New field - S3 object key

}
