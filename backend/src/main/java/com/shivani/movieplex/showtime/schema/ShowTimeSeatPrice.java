
package com.shivani.movieplex.showtime.schema;

import com.shivani.movieplex.common.entity.BaseEntity;
import com.shivani.movieplex.seat.schema.SeatType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(
        name = "showtime_seat_prices",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_showtime_seat_type",
                        columnNames = {"show_time_id", "seat_type"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShowTimeSeatPrice extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_time_id", nullable = false)
    private ShowTime showTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    private SeatType seatType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}
