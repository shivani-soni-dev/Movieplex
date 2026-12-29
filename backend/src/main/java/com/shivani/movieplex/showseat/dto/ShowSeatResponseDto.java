
package com.shivani.movieplex.showseat.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShowSeatResponseDto {

    private Long id;

    private Long seatId;

    private String seatName;

    private String rowLabel;

    private Integer seatNumber;

    private String seatType;

    private Boolean booked;
}
