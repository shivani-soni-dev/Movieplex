package com.shivani.movieplex.seat.controller;

import com.shivani.movieplex.screen.service.ScreenService;
import com.shivani.movieplex.seat.dto.SeatRequestDto;
import com.shivani.movieplex.seat.dto.SeatResponseDto;
import com.shivani.movieplex.seat.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/seats")
public class SeatController {


    private final ScreenService screenService;
    private final SeatService seatService;

    //add seat
    @PostMapping
    public ResponseEntity<SeatResponseDto> addSeat(@Valid @RequestBody SeatRequestDto requestDto){
       SeatResponseDto seat = seatService.addSeat(requestDto);
       return  ResponseEntity.status(HttpStatus.CREATED).body(seat);
    }

    // ad seat in bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<SeatResponseDto>> addSeatInBulk(@Valid @RequestBody  List<SeatRequestDto> requestDtoList){
        List<SeatResponseDto> seats = seatService.addSeatInBulk(requestDtoList);
        return  ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }



    // get seat by id
    @GetMapping("/{id}")
    public ResponseEntity<SeatResponseDto> getSeatById(@PathVariable Long id){
        SeatResponseDto seat = seatService.getSeatById(id);
        return ResponseEntity.ok(seat);

    }

    //get all seats by scree
    @GetMapping("/with-screen/{screenId}")
    public ResponseEntity<List<SeatResponseDto>> getAllSeatsByScreen(@PathVariable Long screenId){
        List<SeatResponseDto> seats = seatService.getAllSeatsByScreen(screenId);
        return ResponseEntity.ok(seats);
    }

    // update seat
    @PutMapping("/{id}")
    public ResponseEntity<SeatResponseDto> updateSeat(@PathVariable Long id, SeatRequestDto requestDto){
       SeatResponseDto updatedSeat = seatService.updateSeat(id,requestDto);
       return ResponseEntity.ok(updatedSeat);
    }

    // delete seat
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSeat(@PathVariable Long id){
        seatService.deleteSeat(id);
        return ResponseEntity.ok("seat deleted with id:"+id+" successfully");
    }
}
