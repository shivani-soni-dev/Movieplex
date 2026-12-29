
package com.shivani.movieplex.showseat.controller;

import com.shivani.movieplex.showseat.dto.ShowSeatResponseDto;
import com.shivani.movieplex.showseat.service.ShowSeatService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/show-seats")
@RequiredArgsConstructor
public class ShowSeatController {

    private final ShowSeatService showSeatService;

    @GetMapping("/showtime/{showTimeId}")
    public ResponseEntity<List<ShowSeatResponseDto>> getSeatsByShowTime(
            @PathVariable Long showTimeId) {

        return ResponseEntity.ok(
                showSeatService.getSeatsByShowTime(showTimeId)
        );
    }
}
