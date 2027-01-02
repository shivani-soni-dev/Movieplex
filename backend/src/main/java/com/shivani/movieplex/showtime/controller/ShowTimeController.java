package com.shivani.movieplex.showtime.controller;

import com.shivani.movieplex.showtime.dto.ShowTimeRequestDto;
import com.shivani.movieplex.showtime.dto.ShowTimeResponseDto;
import com.shivani.movieplex.showtime.service.ShowTimeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/showtimes")
@RequiredArgsConstructor
public class ShowTimeController {

    private final ShowTimeService showTimeService;

    // Create ShowTime
    @PostMapping
    public ResponseEntity<ShowTimeResponseDto> createShowTime(
            @Valid @RequestBody ShowTimeRequestDto requestDto) {

        ShowTimeResponseDto response =
                showTimeService.createShowTime(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Create ShowTime in bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<ShowTimeResponseDto>> createShowTimeInBulk(@RequestBody List<@Valid ShowTimeRequestDto> requestDtoList){
        return ResponseEntity.status(HttpStatus.CREATED).body(showTimeService.createShowTimeInBulk(requestDtoList));
    }

    // Get All ShowTimes
    @GetMapping
    public ResponseEntity<List<ShowTimeResponseDto>> getAllShowTimes() {

        return ResponseEntity.ok(showTimeService.getAllShowTimes());
    }

    // Get ShowTime By ID
    @GetMapping("/{id}")
    public ResponseEntity<ShowTimeResponseDto> getShowTimeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(showTimeService.getShowTimeById(id));
    }

    // Update ShowTime
    @PutMapping("/{id}")
    public ResponseEntity<ShowTimeResponseDto> updateShowTime(
            @PathVariable Long id,
            @Valid @RequestBody ShowTimeRequestDto requestDto) {

        return ResponseEntity.ok(
                showTimeService.updateShowTime(id, requestDto)
        );
    }

    // Delete ShowTime
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShowTime(@PathVariable Long id) {

        showTimeService.deleteShowTime(id);

        return ResponseEntity.noContent().build();
    }

    // Get ShowTimes By Movie
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowTimeResponseDto>> getShowTimesByMovie(
            @PathVariable Long movieId) {

        return ResponseEntity.ok(
                showTimeService.getShowTimesByMovie(movieId)
        );
    }

    // Get ShowTimes By Screen
    @GetMapping("/screen/{screenId}")
    public ResponseEntity<List<ShowTimeResponseDto>> getShowTimesByScreen(
            @PathVariable Long screenId) {

        return ResponseEntity.ok(
                showTimeService.getShowTimesByScreen(screenId)
        );
    }

    // Get ShowTimes By Movie And Date
    @GetMapping("/movie/{movieId}/date/{showDate}")
    public ResponseEntity<List<ShowTimeResponseDto>> getShowTimesByMovieAndDate(
            @PathVariable Long movieId,
            @PathVariable LocalDate showDate) {

        return ResponseEntity.ok(
                showTimeService.getShowTimesByMovieAndDate(movieId, showDate)
        );
    }

    @GetMapping("/cinema/{cinemaId}/date/{showDate}")
    public ResponseEntity<List<ShowTimeResponseDto>> getShowTimesByCinemaAndDate(
            @PathVariable Long cinemaId,
            @PathVariable LocalDate showDate) {

        return ResponseEntity.ok(
                showTimeService.getShowTimesByCinemaAndDate(cinemaId, showDate)
        );
    }

    @GetMapping("/movie/{movieId}/cinema/{cinemaId}/date/{showDate}")
    public ResponseEntity<List<ShowTimeResponseDto>> getShowTimesByMovieCinemaAndDate(
            @PathVariable Long movieId,
            @PathVariable Long cinemaId,
            @PathVariable LocalDate showDate) {

        return ResponseEntity.ok(
                showTimeService.getShowTimesByMovieCinemaAndDate(
                        movieId, cinemaId, showDate)
        );
    }

    @PostMapping("/initialize-seats")
    public ResponseEntity<String> initializeSeatsForAllShowTimes() {

        showTimeService.initializeSeatsForAllShowTimes();

        return ResponseEntity.ok("Seats initialized for all showtimes");
    }

    @PostMapping("/{showTimeId}/initialize-seats")
    public ResponseEntity<String> initializeSeatsForShowTime(
            @PathVariable Long showTimeId) {

        showTimeService.initializeSeatsForShowTime(showTimeId);

        return ResponseEntity.ok(
                "Seats initialized successfully for showtime: " + showTimeId
        );
    }

    @PostMapping("/generate-next-7-days/{movieId}")
    public ResponseEntity<List<ShowTimeResponseDto>> generateUpcomingShowTimes(
            @PathVariable Long movieId) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                showTimeService.generateUpcomingShowTimes(movieId)
        );
    }

//    @PostMapping("/generate-all")
//    public ResponseEntity<List<ShowTimeResponseDto>> generateShowTimesForAllMovies() {
//
//        return ResponseEntity.ok(
//                showTimeService.generateUpcomingShowTimesForAllMovies()
//        );
//    }

    @PostMapping("/generate-all/{city}")
    public ResponseEntity<List<ShowTimeResponseDto>> generateShowTimesForCity(
            @PathVariable String city) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                showTimeService.generateUpcomingShowTimesForCity(city)
        );
    }
}