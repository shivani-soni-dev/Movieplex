
package com.shivani.movieplex.showseat.controller;

import com.shivani.movieplex.showseat.dto.ShowSeatResponseDto;
import com.shivani.movieplex.showseat.service.ShowSeatService;
import com.shivani.movieplex.showtime.repository.ShowTimeRepository;
import com.shivani.movieplex.showtime.schema.ShowTime;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/show-seats")
@RequiredArgsConstructor
public class ShowSeatController {

    private final ShowSeatService showSeatService;
    private final ShowTimeRepository showTimeRepository;

    @GetMapping("/showtime/{showTimeId}")
    public ResponseEntity<List<ShowSeatResponseDto>> getSeatsByShowTime(
            @PathVariable Long showTimeId) {

        return ResponseEntity.ok(
                showSeatService.getSeatsByShowTime(showTimeId)
        );
    }

    @PostMapping("/initialize/{showTimeId}")
    public ResponseEntity<String> initializeSeats(
            @PathVariable Long showTimeId) {

        ShowTime showTime = showTimeRepository.findById(showTimeId)
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        showSeatService.initializeSeatsForShowTime(showTime);

        return ResponseEntity.ok(
                "Show seats initialized successfully for showtime " + showTimeId
        );
    }
}
