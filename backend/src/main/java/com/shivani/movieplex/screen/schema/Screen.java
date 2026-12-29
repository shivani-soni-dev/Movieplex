package com.shivani.movieplex.screen.schema;


import com.shivani.movieplex.cinema.schema.Cinema;
import com.shivani.movieplex.common.entity.BaseEntity;
import com.shivani.movieplex.screen.Enum.ScreenType;
import jakarta.persistence.*;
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
@Table(name = "screens")
@Entity
public class Screen extends BaseEntity {

    @NotBlank
    private String name;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer screenNumber;

    @NotNull
    @Positive
    private Integer capacity;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private ScreenType screenType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    @NotNull
    @Column(nullable = false)
    private Boolean active=true;
}
