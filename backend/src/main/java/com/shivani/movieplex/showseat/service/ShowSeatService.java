
package com.shivani.movieplex.showseat.service;

import com.shivani.movieplex.seat.repository.SeatRepository;
import com.shivani.movieplex.seat.schema.Seat;
import com.shivani.movieplex.showseat.dto.ShowSeatResponseDto;
import com.shivani.movieplex.showseat.repository.ShowSeatRepository;
import com.shivani.movieplex.showseat.schema.ShowSeat;
import com.shivani.movieplex.showtime.schema.ShowTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowSeatService {

    private final ShowSeatRepository showSeatRepository;
    private final SeatRepository seatRepository;

    @Transactional(readOnly = true)
    public List<ShowSeatResponseDto> getSeatsByShowTime(Long showTimeId) {

        return showSeatRepository.findByShowTime_Id(showTimeId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }



    public void initializeSeatsForShowTime(ShowTime showTime) {

        Long showTimeId = showTime.getId();
        Long screenId = showTime.getScreen().getId();

        List<Seat> seats =
                seatRepository.findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
                        screenId
                );

        List<ShowSeat> existingShowSeats =
                showSeatRepository.findByShowTime_Id(showTimeId);

        java.util.Set<Long> existingSeatIds = existingShowSeats.stream()
                .map(showSeat -> showSeat.getSeat().getId())
                .collect(java.util.stream.Collectors.toSet());

        List<ShowSeat> newShowSeats = seats.stream()
                .filter(seat -> !existingSeatIds.contains(seat.getId()))
                .map(seat -> {
                    ShowSeat showSeat = new ShowSeat();
                    showSeat.setShowTime(showTime);
                    showSeat.setSeat(seat);
                    showSeat.setBooked(false);
                    return showSeat;
                })
                .toList();

        showSeatRepository.saveAll(newShowSeats);
    }




    private ShowSeatResponseDto toResponseDto(ShowSeat showSeat) {

        Seat seat = showSeat.getSeat();

        return ShowSeatResponseDto.builder()
                .id(showSeat.getId())
                .seatId(seat.getId())
                .seatName(seat.getRowLabel() + seat.getSeatNumber())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .seatType(seat.getSeatType().name())
                .booked(showSeat.getBooked())
                .build();
    }

}
