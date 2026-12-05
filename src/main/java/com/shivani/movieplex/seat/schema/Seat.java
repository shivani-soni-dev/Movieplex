package com.shivani.movieplex.seat.schema;


import com.shivani.movieplex.common.entity.BaseEntity;
import com.shivani.movieplex.screen.schema.Screen;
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
@Table(name = "seats",uniqueConstraints = {@UniqueConstraint(columnNames = {"screen_id","seatNumber"})})
@Entity
public class Seat extends BaseEntity {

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @NotNull
    @Column(nullable = false)
    private Boolean booked=false;
}
