
package com.shivani.movieplex.seat.controller;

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
@RequestMapping("/api/v1/seats")
public class SeatController {

    private final SeatService seatService;

    // Add seat
    @PostMapping
    public ResponseEntity<SeatResponseDto> addSeat(
            @Valid @RequestBody SeatRequestDto requestDto) {

        SeatResponseDto seat = seatService.addSeat(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(seat);
    }

    // Add seats in bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<SeatResponseDto>> addSeatInBulk(
            @RequestBody List<@Valid SeatRequestDto> requestDtoList) {

        List<SeatResponseDto> seats =
                seatService.addSeatInBulk(requestDtoList);

        return ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }

    // Get seat by ID
    @GetMapping("/{id}")
    public ResponseEntity<SeatResponseDto> getSeatById(
            @PathVariable Long id) {

        return ResponseEntity.ok(seatService.getSeatById(id));
    }

    // Get all seats by screen
    @GetMapping("/with-screen/{screenId}")
    public ResponseEntity<List<SeatResponseDto>> getAllSeatsByScreen(
            @PathVariable Long screenId) {

        return ResponseEntity.ok(
                seatService.getAllSeatsByScreen(screenId));
    }

    // Update seat
    @PutMapping("/{id}")
    public ResponseEntity<SeatResponseDto> updateSeat(
            @PathVariable Long id,
            @Valid @RequestBody SeatRequestDto requestDto) {

        return ResponseEntity.ok(
                seatService.updateSeat(id, requestDto));
    }

    // Delete seat
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeat(@PathVariable Long id) {

        seatService.deleteSeat(id);

        return ResponseEntity.noContent().build();
    }


    // generate seats
    @PostMapping("/generate/{screenId}")
    public ResponseEntity<List<SeatResponseDto>> generateSeats(
            @PathVariable Long screenId) {

        List<SeatResponseDto> seats =
                seatService.generateSeatsForScreen(screenId);

        return ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }

    // Generate seats for all screens according to their capacity
    @PostMapping("/generate-all")
    public ResponseEntity<List<SeatResponseDto>> generateSeatsForAllScreens() {

        List<SeatResponseDto> seats =
                seatService.generateSeatsForAllScreens();

        return ResponseEntity.status(HttpStatus.CREATED).body(seats);
    }

}
