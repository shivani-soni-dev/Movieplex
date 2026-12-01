package com.shivani.movieplex.cinema.controller;

import com.shivani.movieplex.cinema.dto.CinemaRequestDto;
import com.shivani.movieplex.cinema.dto.CinemaResponseDto;
import com.shivani.movieplex.cinema.schema.Cinema;
import com.shivani.movieplex.cinema.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RequestMapping("api/v1/cinemas")
@RequiredArgsConstructor
@RestController
public class CinemaController {

    private final CinemaService cinemaService;

    //add movie
    @PostMapping
    public ResponseEntity<CinemaResponseDto> addmovie(CinemaRequestDto requestDto){
        CinemaResponseDto cinema = cinemaService.addCinema(requestDto);
        return ResponseEntity.ok(cinema);
    }

    // add movie in bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<CinemaResponseDto>> addmovieInBulk(List<CinemaRequestDto> requestDto){
        List<CinemaResponseDto> cinemas = cinemaService.addCinemaInBulk(requestDto);
        return ResponseEntity.ok(cinemas);
    }

    //get all cinema
    @GetMapping
    public ResponseEntity<List<CinemaResponseDto>> getAllCinemas(){
        List<CinemaResponseDto> cinemas = cinemaService.getAllCinemas();
        return ResponseEntity.ok(cinemas);
    }

    // get cinema with id
    @GetMapping("{id}")
    public ResponseEntity<CinemaResponseDto> getCinemaById(Long id){
        CinemaResponseDto cinema = cinemaService.getCinemaById(id);
        return ResponseEntity.ok(cinema);
    }

    // get cinema by city
    @GetMapping("/city/{city}")
    public ResponseEntity<List<CinemaResponseDto>> getCinemaByCity(String city){
        List<CinemaResponseDto> cinemas = cinemaService.getCinemaByCity(city);
        return ResponseEntity.ok(cinemas);
    }

    // update cinema
    @PutMapping("{id}")
    public ResponseEntity<CinemaResponseDto> updateCinema(Long id,CinemaRequestDto requestDto){

        CinemaResponseDto cinema = cinemaService.updateCinema(id,requestDto);

        return ResponseEntity.ok(cinema);
    }

    //delete cinema
    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteCinema(Long id){
        cinemaService.deleteCinema(id);
        return ResponseEntity.ok("cinema deleted with id: "+id);

    }
}
