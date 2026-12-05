package com.shivani.movieplex.seat.service;

import com.shivani.movieplex.screen.repository.ScreenRepository;
import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.screen.service.ScreenService;
import com.shivani.movieplex.seat.dto.SeatRequestDto;
import com.shivani.movieplex.seat.dto.SeatResponseDto;
import com.shivani.movieplex.seat.repository.SeatRepository;
import com.shivani.movieplex.seat.schema.Seat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenService screenService;

    //helper
    private Seat findById(Long id) {
        return seatRepository.findById(id).orElseThrow(()-> new RuntimeException("Seat not found with id: "+id));

    }

    //add seat
    public SeatResponseDto addSeat(SeatRequestDto requestDto){
        Screen screen = screenService.findById(requestDto.getScreenId());  // extracting from helper -> screen service

        Seat seat = new Seat();
        seat.setName(requestDto.getName());
        seat.setSeatNumber(requestDto.getSeatNumber());
        seat.setSeatType(requestDto.getSeatType());
        seat.setBooked(requestDto.getBooked());
        seat.setScreen(screen);

        Seat savedSeat = seatRepository.save(seat);

        return mapToResposnse(savedSeat);
    }

    // ad seat in bulk
    public List<SeatResponseDto> addSeatInBulk(List<SeatRequestDto> requestDto){
        return requestDto.stream().map(this::addSeat).toList();
    }

    private SeatResponseDto mapToResposnse(Seat seat) {

        return SeatResponseDto.builder()
                .name(seat.getName())
                .seatNumber(seat.getSeatNumber())
                .screenName(seat.getScreen().getName())
                .seatType(seat.getSeatType())
                .booked(seat.getBooked())
                .screenId(seat.getId())
                .build();
    }

    // get seat by id
    public SeatResponseDto getSeatById(Long id){
        Seat seat = seatRepository.findById(id).orElseThrow(()-> new RuntimeException("seat not found with id: "+id));
        return mapToResposnse(seat);

    }

    //get all seats by screen
    public List<SeatResponseDto> getAllSeatsByScreen(Long screenId){
        List<Seat> seat = seatRepository.findByScreen(screenId);
        return seat.stream().map(this::mapToResposnse).toList();
    }

    // update seat
    public SeatResponseDto updateSeat(Long id, SeatRequestDto requestDto){
        Seat seat  = seatRepository.findById(id).orElseThrow(()-> new RuntimeException("seat not found with id: "+id));
        Screen screen = screenService.findById(requestDto.getScreenId());

        seat.setName(requestDto.getName());
        seat.setScreen(screen);
        seat.setBooked(requestDto.getBooked());
        seat.setSeatType(requestDto.getSeatType());
        seat.setSeatNumber(requestDto.getSeatNumber());

        Seat updatedSeat = seatRepository.save(seat);

        return mapToResposnse(updatedSeat);
    }

    // delete seat
    public void deleteSeat(Long id){
        Seat seat = findById(id);
        seat.setDeletedAt(LocalDateTime.now());
        seat.setBooked(false);
        seatRepository.save(seat);

    }


}
