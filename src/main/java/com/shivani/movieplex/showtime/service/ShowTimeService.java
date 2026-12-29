package com.shivani.movieplex.showtime.service;


import com.shivani.movieplex.movie.repository.MovieRepository;

import com.shivani.movieplex.movie.schema.Movie;
import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.screen.service.ScreenService;
import com.shivani.movieplex.showseat.service.ShowSeatService;
import com.shivani.movieplex.showtime.dto.ShowTimeRequestDto;
import com.shivani.movieplex.showtime.dto.ShowTimeResponseDto;

import com.shivani.movieplex.showtime.mapper.ShowTimeMapper;
import com.shivani.movieplex.showtime.repository.ShowTimeRepository;

import com.shivani.movieplex.showtime.schema.ShowTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowTimeService {

    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;
    private final ScreenService screenService;
    private final ShowTimeMapper showTimeMapper;
    private final ShowSeatService showSeatService;

    // Create ShowTime
    public ShowTimeResponseDto createShowTime(ShowTimeRequestDto requestDto) {

        Movie movie = movieRepository.findById(requestDto.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        Screen screen = screenService.findById(requestDto.getScreenId());

        ShowTime showTime = showTimeMapper.toEntity(requestDto);


        showTime.setMovie(movie);
        showTime.setScreen(screen);
        LocalTime endTime = requestDto.getStartTime()     // calculate complete movie time based on start time and movie duration
                .plusMinutes(movie.getDurationMinutes());

        showTime.setEndTime(endTime);

        ShowTime savedShowTime = showTimeRepository.save(showTime);

        // Initialize seats for this showtime
        showSeatService.initializeSeatsForShowTime(savedShowTime);


        return showTimeMapper.toResponseDto(savedShowTime);
    }

    // create show time in bulk
    public List<ShowTimeResponseDto> createShowTimeInBulk(List<ShowTimeRequestDto> requestDtoList){
        return requestDtoList.stream().map(this::createShowTime).toList();
    }

    // Get All ShowTimes
    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getAllShowTimes() {

        return showTimeRepository.findAll()
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    // Get ShowTime By ID
    @Transactional(readOnly = true)
    public ShowTimeResponseDto getShowTimeById(Long id) {

        ShowTime showTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ShowTime not found"));

        return showTimeMapper.toResponseDto(showTime);
    }

    // Update ShowTime
    public ShowTimeResponseDto updateShowTime(
            Long id,
            ShowTimeRequestDto requestDto) {

        ShowTime existingShowTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ShowTime not found"));

        Movie movie = movieRepository.findById(requestDto.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        Screen screen = screenService.findById(requestDto.getScreenId());

        showTimeMapper.updateEntity(requestDto, existingShowTime);

        existingShowTime.setMovie(movie);
        existingShowTime.setScreen(screen);
        LocalTime endTime = requestDto.getStartTime()
                .plusMinutes(movie.getDurationMinutes());
        existingShowTime.setEndTime(endTime);

        ShowTime updatedShowTime = showTimeRepository.save(existingShowTime);

        return showTimeMapper.toResponseDto(updatedShowTime);
    }

    // Delete ShowTime
    public void deleteShowTime(Long id) {

        ShowTime showTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ShowTime not found"));

        showTime.setDeletedAt(LocalDateTime.now());
        showTimeRepository.save(showTime);
    }

    // Get ShowTimes By Movie
    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovie(Long movieId) {

        return showTimeRepository.findByMovie_Id(movieId)
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    // Get ShowTimes By Screen
    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByScreen(Long screenId) {

        return showTimeRepository.findByScreen_Id(screenId)
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    // Get ShowTimes By Movie And Date
    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovieAndDate(
            Long movieId, LocalDate showDate) {

        return showTimeRepository.findByMovie_IdAndShowDate(movieId, showDate)
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByCinemaAndDate(
            Long cinemaId, LocalDate showDate) {

        return showTimeRepository
                .findByScreen_Cinema_IdAndShowDate(cinemaId, showDate)
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovieCinemaAndDate(
            Long movieId, Long cinemaId, LocalDate showDate) {

        return showTimeRepository
                .findByMovie_IdAndScreen_Cinema_IdAndShowDate(
                        movieId, cinemaId, showDate)
                .stream()
                .map(showTimeMapper::toResponseDto)
                .toList();
    }

    public void initializeSeatsForAllShowTimes() {

        List<ShowTime> showTimes = showTimeRepository.findAll();

        showTimes.forEach(showSeatService::initializeSeatsForShowTime);
    }

    @Transactional
    public void initializeSeatsForShowTime(Long showTimeId) {

        ShowTime showTime = showTimeRepository.findById(showTimeId)
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        showSeatService.initializeSeatsForShowTime(showTime);
    }

}