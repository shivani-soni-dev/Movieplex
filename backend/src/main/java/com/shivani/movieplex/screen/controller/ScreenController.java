package com.shivani.movieplex.screen.controller;

import com.shivani.movieplex.screen.dto.ScreenRequestDto;
import com.shivani.movieplex.screen.dto.ScreenResponseDto;

import com.shivani.movieplex.screen.service.ScreenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/screens")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenService screenService;

    // add screen
    @PostMapping
    public ResponseEntity<ScreenResponseDto> addScreen(@Valid @RequestBody ScreenRequestDto requestDto){
        ScreenResponseDto screen = screenService.addScreen(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(screen);
    }

    // add screens in bulk
    @PostMapping("/bulk")
    public ResponseEntity<List<ScreenResponseDto>> addScreenInBulk( @RequestBody List<@Valid ScreenRequestDto> requestDtoList){
        List<ScreenResponseDto> screen = screenService.addScreenInBulk(requestDtoList);
        return ResponseEntity.ok(screen);
    }

    //get all screens
    @GetMapping
    public ResponseEntity<List<ScreenResponseDto>> getAllScreen(){
        List<ScreenResponseDto> screens = screenService.getAllScreen();
        return ResponseEntity.ok(screens);
    }

    //get screen by id
    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponseDto> getScreenById(@PathVariable Long id){
        ScreenResponseDto screen = screenService.getScreenById(id);
        return ResponseEntity.ok(screen);
    }

    //get screen by cinema and city
    @GetMapping("/cinema/city")
    public ResponseEntity<List<ScreenResponseDto>> getScreenByCinemaByCity(@RequestParam String cinemaName,@RequestParam String cityName){
        List<ScreenResponseDto> screens = screenService.getScreenByCinemaByCity(cinemaName, cityName);
        return ResponseEntity.ok(screens);
    }

    //update screen
    @PutMapping("/{id}")
    public ResponseEntity<ScreenResponseDto> updateScreen(@PathVariable Long id,@Valid @RequestBody ScreenRequestDto requestDto){
        ScreenResponseDto screen = screenService.updateScreen(id, requestDto);
        return ResponseEntity.ok(screen);
    }

    // delete screen
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteScreen(@PathVariable Long id){
        screenService.deleteScreen(id);
        return ResponseEntity.ok("screen deleted successfully");
    }
}
