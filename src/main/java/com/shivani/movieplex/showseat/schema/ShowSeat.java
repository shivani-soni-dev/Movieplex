package com.shivani.movieplex.showseat.schema;

import com.shivani.movieplex.common.entity.BaseEntity;
import com.shivani.movieplex.seat.schema.Seat;
import com.shivani.movieplex.showtime.schema.ShowTime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "show_seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_showtime_seat",
                        columnNames = {"show_time_id", "seat_id"}
                )
        }
)
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShowSeat extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_time_id", nullable = false)
    private ShowTime showTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "booked", nullable = false)
    private Boolean booked = false;
}
