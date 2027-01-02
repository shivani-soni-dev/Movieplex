
package com.shivani.movieplex.showtime.service;

import com.shivani.movieplex.movie.repository.MovieRepository;
import com.shivani.movieplex.movie.schema.Movie;
import com.shivani.movieplex.screen.repository.ScreenRepository;
import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.seat.schema.SeatType;
import com.shivani.movieplex.showseat.service.ShowSeatService;
import com.shivani.movieplex.showtime.dto.ShowTimeRequestDto;
import com.shivani.movieplex.showtime.dto.ShowTimeResponseDto;
import com.shivani.movieplex.showtime.mapper.ShowTimeMapper;
import com.shivani.movieplex.showtime.repository.ShowTimeRepository;
import com.shivani.movieplex.showtime.repository.ShowTimeSeatPriceRepository;
import com.shivani.movieplex.showtime.schema.ShowTime;
import com.shivani.movieplex.showtime.schema.ShowTimeSeatPrice;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowTimeService {

    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowTimeMapper showTimeMapper;
    private final ShowSeatService showSeatService;
    private final ShowTimeSeatPriceRepository showTimeSeatPriceRepository;

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    @Value("${movieplex.showtime.schedule-days:15}")
    private int scheduleDays;

    @Value("${movieplex.showtime.opening-time:10:00}")
    private LocalTime openingTime;

    @Value("${movieplex.showtime.closing-time:23:30}")
    private LocalTime closingTime;

    @Value("${movieplex.showtime.cleaning-gap-minutes:30}")
    private int cleaningGapMinutes;


    // VALIDATE SCHEDULING CONFIGURATION

    private void validateConfiguration() {

        if (scheduleDays <= 0) {
            throw new IllegalArgumentException(
                    "Schedule days must be greater than zero"
            );
        }

        if (openingTime == null || closingTime == null
                || !closingTime.isAfter(openingTime)) {
            throw new IllegalArgumentException(
                    "Invalid cinema opening or closing time"
            );
        }

        if (cleaningGapMinutes < 0) {
            throw new IllegalArgumentException(
                    "Cleaning gap cannot be negative"
            );
        }
    }


    // CALCULATE END TIME SAFELY

    private LocalTime calculateEndTime(
            LocalDate showDate,
            LocalTime startTime,
            Integer durationMinutes) {

        if (showDate == null || startTime == null) {
            throw new IllegalArgumentException(
                    "Show date and start time are required"
            );
        }

        if (durationMinutes == null || durationMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Movie duration must be greater than zero"
            );
        }

        LocalDateTime startDateTime =
                LocalDateTime.of(showDate, startTime);

        LocalDateTime endDateTime =
                startDateTime.plusMinutes(durationMinutes);

        if (!endDateTime.toLocalDate().equals(showDate)) {
            throw new IllegalArgumentException(
                    "Movie cannot finish after midnight"
            );
        }

        return endDateTime.toLocalTime();
    }


    // CREATE SHOWTIME

    public ShowTimeResponseDto createShowTime(
            ShowTimeRequestDto requestDto) {

        Movie movie = movieRepository.findById(
                requestDto.getMovieId()
        ).orElseThrow(() ->
                new RuntimeException("Movie not found"));

        Screen screen = screenRepository.findById(
                requestDto.getScreenId()
        ).orElseThrow(() ->
                new RuntimeException("Screen not found"));

        LocalTime endTime = calculateEndTime(
                requestDto.getShowDate(),
                requestDto.getStartTime(),
                movie.getDurationMinutes()
        );

        validateNoOverlap(
                screen.getId(),
                requestDto.getShowDate(),
                requestDto.getStartTime(),
                endTime,
                null
        );

        ShowTime showTime =
                showTimeMapper.toEntity(requestDto);

        showTime.setMovie(movie);
        showTime.setScreen(screen);
        showTime.setEndTime(endTime);

        ShowTime savedShowTime =
                showTimeRepository.save(showTime);

        // Initialize seats
        showSeatService.initializeSeatsForShowTime(
                savedShowTime
        );

        // Create seat-category prices
        createSeatPrices(savedShowTime);

        return showTimeMapper.toResponseDto(savedShowTime);
    }


    // CREATE SHOWTIMES IN BULK

    public List<ShowTimeResponseDto> createShowTimeInBulk(
            List<ShowTimeRequestDto> requestDtoList) {

        return requestDtoList.stream()
                .map(this::createShowTime)
                .toList();
    }


    // CREATE SEAT CATEGORY PRICES

    private void createSeatPrices(ShowTime showTime) {

        BigDecimal regularPrice =
                showTime.getTicketPrice();

        BigDecimal premiumPrice =
                regularPrice.add(new BigDecimal("70"));

        BigDecimal reclinerPrice =
                regularPrice.add(new BigDecimal("170"));

        List<ShowTimeSeatPrice> prices = List.of(

                createPrice(
                        showTime,
                        SeatType.REGULAR,
                        regularPrice
                ),

                createPrice(
                        showTime,
                        SeatType.PREMIUM,
                        premiumPrice
                ),

                createPrice(
                        showTime,
                        SeatType.RECLINER,
                        reclinerPrice
                )
        );

        showTimeSeatPriceRepository.saveAll(prices);
    }


    private ShowTimeSeatPrice createPrice(
            ShowTime showTime,
            SeatType seatType,
            BigDecimal price) {

        ShowTimeSeatPrice seatPrice =
                new ShowTimeSeatPrice();

        seatPrice.setShowTime(showTime);
        seatPrice.setSeatType(seatType);
        seatPrice.setPrice(price);

        return seatPrice;
    }


    // CHECK SHOWTIME OVERLAP AND CLEANING GAP

    private void validateNoOverlap(
            Long screenId,
            LocalDate showDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludedShowTimeId) {

        validateConfiguration();

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required"
            );
        }

        if (startTime.isBefore(openingTime)) {
            throw new IllegalArgumentException(
                    "Movies cannot start before " + openingTime
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Invalid showtime: end time must be after start time"
            );
        }

        if (endTime.isAfter(closingTime)) {
            throw new IllegalArgumentException(
                    "Movies must finish by " + closingTime
            );
        }

        List<ShowTime> existing =
                showTimeRepository
                        .findByScreen_IdAndShowDateAndDeletedAtIsNull(
                                screenId,
                                showDate
                        );

        boolean conflict = existing.stream()
                .filter(show ->
                        excludedShowTimeId == null
                                || !show.getId().equals(excludedShowTimeId)
                )
                .anyMatch(show ->
                        startTime.isBefore(
                                show.getEndTime()
                                        .plusMinutes(cleaningGapMinutes)
                        )
                                &&
                                endTime.plusMinutes(cleaningGapMinutes)
                                        .isAfter(show.getStartTime())
                );

        if (conflict) {
            throw new IllegalArgumentException(
                    "Showtime conflicts with another movie or its "
                            + cleaningGapMinutes
                            + "-minute cleaning gap"
            );
        }
    }


    // GET ALL SHOWTIMES

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getAllShowTimes() {

        return showTimeRepository.findAll()
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // GET SHOWTIME BY ID

    @Transactional(readOnly = true)
    public ShowTimeResponseDto getShowTimeById(Long id) {

        ShowTime showTime =
                showTimeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("ShowTime not found"));

        if (showTime.getDeletedAt() != null) {
            throw new RuntimeException("ShowTime not found");
        }

        return showTimeMapper.toResponseDto(showTime);
    }


    // UPDATE SHOWTIME

    public ShowTimeResponseDto updateShowTime(
            Long id,
            ShowTimeRequestDto requestDto) {

        ShowTime existingShowTime =
                showTimeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("ShowTime not found"));

        if (existingShowTime.getDeletedAt() != null) {
            throw new RuntimeException("ShowTime not found");
        }

        Movie movie = movieRepository.findById(
                requestDto.getMovieId()
        ).orElseThrow(() ->
                new RuntimeException("Movie not found"));

        Screen screen = screenRepository.findById(
                requestDto.getScreenId()
        ).orElseThrow(() ->
                new RuntimeException("Screen not found"));

        LocalTime endTime = calculateEndTime(
                requestDto.getShowDate(),
                requestDto.getStartTime(),
                movie.getDurationMinutes()
        );

        validateNoOverlap(
                screen.getId(),
                requestDto.getShowDate(),
                requestDto.getStartTime(),
                endTime,
                id
        );

        showTimeMapper.updateEntity(
                requestDto,
                existingShowTime
        );

        existingShowTime.setMovie(movie);
        existingShowTime.setScreen(screen);
        existingShowTime.setEndTime(endTime);

        ShowTime updated =
                showTimeRepository.save(existingShowTime);

        // Update seat-category prices
        List<ShowTimeSeatPrice> oldPrices =
                showTimeSeatPriceRepository
                        .findByShowTime_Id(id);

        showTimeSeatPriceRepository.deleteAll(oldPrices);

        createSeatPrices(updated);

        return showTimeMapper.toResponseDto(updated);
    }


    // DELETE SHOWTIME

    public void deleteShowTime(Long id) {

        ShowTime showTime =
                showTimeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("ShowTime not found"));

        if (showTime.getDeletedAt() != null) {
            throw new RuntimeException("ShowTime not found");
        }

        showTime.setDeletedAt(LocalDateTime.now(ZONE));

        showTimeRepository.save(showTime);
    }


    // GET SHOWTIMES BY MOVIE

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovie(
            Long movieId) {

        return showTimeRepository.findByMovie_Id(movieId)
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // GET SHOWTIMES BY SCREEN

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByScreen(
            Long screenId) {

        return showTimeRepository.findByScreen_Id(screenId)
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // GET SHOWTIMES BY MOVIE AND DATE

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovieAndDate(
            Long movieId,
            LocalDate showDate) {

        return showTimeRepository
                .findByMovie_IdAndShowDate(movieId, showDate)
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // GET SHOWTIMES BY CINEMA AND DATE

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByCinemaAndDate(
            Long cinemaId,
            LocalDate showDate) {

        return showTimeRepository
                .findByScreen_Cinema_IdAndShowDate(
                        cinemaId,
                        showDate
                )
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // GET SHOWTIMES BY MOVIE, CINEMA AND DATE

    @Transactional(readOnly = true)
    public List<ShowTimeResponseDto> getShowTimesByMovieCinemaAndDate(
            Long movieId,
            Long cinemaId,
            LocalDate showDate) {

        return showTimeRepository
                .findByMovie_IdAndScreen_Cinema_IdAndShowDate(
                        movieId,
                        cinemaId,
                        showDate
                )
                .stream()
                .filter(show -> show.getDeletedAt() == null)
                .map(showTimeMapper::toResponseDto)
                .toList();
    }


    // INITIALIZE SEATS FOR ALL SHOWTIMES

    public void initializeSeatsForAllShowTimes() {

        List<ShowTime> showTimes =
                showTimeRepository.findAll();

        showTimes.stream()
                .filter(show -> show.getDeletedAt() == null)
                .forEach(showSeatService::initializeSeatsForShowTime);
    }


    // INITIALIZE SEATS FOR ONE SHOWTIME

    public void initializeSeatsForShowTime(Long showTimeId) {

        ShowTime showTime =
                showTimeRepository.findById(showTimeId)
                        .orElseThrow(() ->
                                new RuntimeException("Showtime not found"));

        if (showTime.getDeletedAt() != null) {
            throw new RuntimeException("Showtime not found");
        }

        showSeatService.initializeSeatsForShowTime(showTime);
    }


    // GENERATE SHOWTIMES FOR ONE MOVIE

    public List<ShowTimeResponseDto> generateUpcomingShowTimes(
            Long movieId) {

        validateConfiguration();

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        if (movie.getDeletedAt() != null) {
            throw new RuntimeException("Movie not found");
        }

        List<Screen> screens =
                screenRepository.findByActiveTrueAndDeletedAtIsNull();

        List<ShowTimeResponseDto> generated =
                new ArrayList<>();

        LocalDate today = LocalDate.now(ZONE);

        List<LocalTime> slots = List.of(
                openingTime,
                openingTime.plusHours(4),
                openingTime.plusHours(8)
        );

        for (int day = 0; day < scheduleDays; day++) {

            LocalDate date = today.plusDays(day + 1);

            for (Screen screen : screens) {

                for (LocalTime startTime : slots) {

                    LocalTime endTime;

                    try {
                        endTime = calculateEndTime(
                                date,
                                startTime,
                                movie.getDurationMinutes()
                        );
                    } catch (IllegalArgumentException exception) {
                        continue;
                    }

                    if (startTime.isBefore(openingTime)
                            || endTime.isAfter(closingTime)) {
                        continue;
                    }

                    List<ShowTime> existing =
                            showTimeRepository
                                    .findByScreen_IdAndShowDateAndDeletedAtIsNull(
                                            screen.getId(),
                                            date
                                    );

                    if (hasConflict(
                            existing,
                            startTime,
                            endTime,
                            null
                    )) {
                        continue;
                    }

                    BigDecimal price =
                            calculateRegularPrice(startTime, date);

                    ShowTimeRequestDto request =
                            ShowTimeRequestDto.builder()
                                    .movieId(movieId)
                                    .screenId(screen.getId())
                                    .showDate(date)
                                    .startTime(startTime)
                                    .ticketPrice(price)
                                    .build();

                    generated.add(createShowTime(request));
                }
            }
        }

        return generated;
    }


    // CHECK CONFLICT FOR GENERATED SHOWTIMES

    private boolean hasConflict(
            List<ShowTime> existing,
            LocalTime startTime,
            LocalTime endTime,
            Long excludedShowTimeId) {

        return existing.stream()
                .filter(show ->
                        excludedShowTimeId == null
                                || !show.getId().equals(excludedShowTimeId)
                )
                .anyMatch(show ->
                        startTime.isBefore(
                                show.getEndTime()
                                        .plusMinutes(cleaningGapMinutes)
                        )
                                &&
                                endTime.plusMinutes(cleaningGapMinutes)
                                        .isAfter(show.getStartTime())
                );
    }


    // GENERATE SHOWTIMES FOR A PARTICULAR CITY

    public List<ShowTimeResponseDto> generateUpcomingShowTimesForCity(
            String city) {

        validateConfiguration();

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "City name cannot be empty"
            );
        }

        // Get active movies
        List<Movie> movies =
                movieRepository.findAll()
                        .stream()
                        .filter(movie -> movie.getDeletedAt() == null)
                        .sorted((a, b) ->
                                a.getId().compareTo(b.getId()))
                        .toList();

        // Get active screens in the requested city
        List<Screen> screens =
                screenRepository.findByActiveTrueAndDeletedAtIsNull()
                        .stream()
                        .filter(screen ->
                                screen.getCinema() != null
                                        &&
                                        Boolean.TRUE.equals(
                                                screen.getCinema().getActive()
                                        )
                                        &&
                                        screen.getCinema().getDeletedAt() == null
                                        &&
                                        screen.getCinema().getCity() != null
                                        &&
                                        screen.getCinema().getCity()
                                                .trim()
                                                .equalsIgnoreCase(city.trim())
                        )
                        .sorted((a, b) ->
                                a.getId().compareTo(b.getId()))
                        .toList();

        if (movies.isEmpty()) {
            throw new RuntimeException(
                    "No active movies found"
            );
        }

        if (screens.isEmpty()) {
            throw new RuntimeException(
                    "No active screens found in " + city
            );
        }

        List<ShowTimeResponseDto> generated =
                new ArrayList<>();

        LocalDate tomorrow =
                LocalDate.now(ZONE).plusDays(1);

        // Generate schedules for the configured number of days
        for (int day = 0; day < scheduleDays; day++) {

            LocalDate date = tomorrow.plusDays(day);

            for (int screenIndex = 0;
                 screenIndex < screens.size();
                 screenIndex++) {

                Screen screen = screens.get(screenIndex);

                List<ShowTime> existing =
                        showTimeRepository
                                .findByScreen_IdAndShowDateAndDeletedAtIsNull(
                                        screen.getId(),
                                        date
                                );

                // Skip screens that already have a schedule
                if (!existing.isEmpty()) {
                    continue;
                }

                // Stagger opening times across screens
                LocalDateTime nextStartDateTime =
                        LocalDateTime.of(
                                date,
                                openingTime.plusMinutes(
                                        (screenIndex % 4) * 15L
                                )
                        );

                // Select a different starting movie
                int movieIndex =
                        (day + screenIndex) % movies.size();

                while (nextStartDateTime.toLocalDate().equals(date)
                        && nextStartDateTime.toLocalTime()
                        .isBefore(closingTime)) {

                    Movie movie =
                            movies.get(movieIndex % movies.size());

                    Integer duration =
                            movie.getDurationMinutes();

                    if (duration == null || duration <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid duration for movie: "
                                        + movie.getTitle()
                        );
                    }

                    LocalTime startTime =
                            nextStartDateTime.toLocalTime();

                    // Calculate using LocalDateTime to avoid midnight wrapping
                    LocalDateTime endDateTime =
                            nextStartDateTime.plusMinutes(duration);

                    // Do not schedule a movie on the next date
                    if (!endDateTime.toLocalDate().equals(date)) {
                        break;
                    }

                    LocalTime endTime =
                            endDateTime.toLocalTime();

                    // Movie must finish by closing time
                    if (!endTime.isAfter(startTime)
                            || endTime.isAfter(closingTime)) {
                        break;
                    }

                    BigDecimal price =
                            calculateRegularPrice(startTime, date);

                    ShowTimeRequestDto request =
                            ShowTimeRequestDto.builder()
                                    .movieId(movie.getId())
                                    .screenId(screen.getId())
                                    .showDate(date)
                                    .startTime(startTime)
                                    .ticketPrice(price)
                                    .build();

                    ShowTimeResponseDto created =
                            createShowTime(request);

                    generated.add(created);

                    // Next movie starts after the cleaning interval
                    nextStartDateTime =
                            endDateTime.plusMinutes(
                                    cleaningGapMinutes
                            );

                    movieIndex++;
                }
            }
        }

        return generated;
    }


    // CALCULATE REGULAR SEAT PRICE

    private BigDecimal calculateRegularPrice(
            LocalTime startTime,
            LocalDate date) {

        BigDecimal price =
                new BigDecimal("180");

        // Evening surcharge
        if (!startTime.isBefore(LocalTime.of(18, 0))) {
            price = price.add(new BigDecimal("50"));
        }

        // Weekend surcharge
        if (date.getDayOfWeek().getValue() >= 6) {
            price = price.add(new BigDecimal("30"));
        }

        return price;
    }
}
