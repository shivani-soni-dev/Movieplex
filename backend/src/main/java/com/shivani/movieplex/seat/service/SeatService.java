
package com.shivani.movieplex.seat.service;

import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.screen.service.ScreenService;
import com.shivani.movieplex.seat.dto.SeatRequestDto;
import com.shivani.movieplex.seat.dto.SeatResponseDto;
import com.shivani.movieplex.seat.repository.SeatRepository;
import com.shivani.movieplex.seat.schema.Seat;
import com.shivani.movieplex.seat.schema.SeatType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenService screenService;

    // Helper
    private Seat findById(Long id) {
        return seatRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Seat not found with id: " + id));
    }

    // Add seat
    public SeatResponseDto addSeat(SeatRequestDto requestDto) {

        Screen screen = screenService.findById(requestDto.getScreenId());

        Seat seat = new Seat();
        seat.setRowLabel(requestDto.getRowLabel().trim().toUpperCase());
        seat.setSeatNumber(requestDto.getSeatNumber());
        seat.setSeatType(requestDto.getSeatType());
        seat.setScreen(screen);

        Seat savedSeat = seatRepository.save(seat);

        return mapToResponse(savedSeat);
    }

    // Add seats in bulk
    @Transactional
    public List<SeatResponseDto> addSeatInBulk(
            List<SeatRequestDto> requestDtos) {

        return requestDtos.stream()
                .map(this::addSeat)
                .toList();
    }

    // Entity to DTO mapping
    private SeatResponseDto mapToResponse(Seat seat) {

        return SeatResponseDto.builder()
                .id(seat.getId())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .screenName(seat.getScreen().getName())
                .seatType(seat.getSeatType())
                .screenId(seat.getScreen().getId())
                .build();
    }

    // Get seat by ID
    public SeatResponseDto getSeatById(Long id) {
        return mapToResponse(findById(id));
    }

    // Get all seats by screen
    public List<SeatResponseDto> getAllSeatsByScreen(Long screenId) {

        List<Seat> seats = seatRepository.findByScreen_IdOrderByRowLabelAscSeatNumberAsc(screenId);

        return seats.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update seat
    public SeatResponseDto updateSeat(Long id, SeatRequestDto requestDto) {

        Seat seat = findById(id);
        Screen screen = screenService.findById(requestDto.getScreenId());

        seat.setRowLabel(requestDto.getRowLabel().trim().toUpperCase());
        seat.setScreen(screen);
        seat.setSeatType(requestDto.getSeatType());
        seat.setSeatNumber(requestDto.getSeatNumber());

        Seat updatedSeat = seatRepository.save(seat);

        return mapToResponse(updatedSeat);
    }

    // Delete seat (soft delete)
    public void deleteSeat(Long id) {

        Seat seat = findById(id);
        seat.setDeletedAt(LocalDateTime.now());

        seatRepository.save(seat);
    }


    @Transactional
    public List<SeatResponseDto> generateSeatsForScreen(Long screenId) {

        Screen screen = screenService.findById(screenId);

        List<Seat> existingSeats =
                seatRepository.findByScreen_IdOrderByRowLabelAscSeatNumberAsc(screenId);

        if (!existingSeats.isEmpty()) {
            throw new RuntimeException(
                    "Seats already exist for this screen");
        }

        int capacity = screen.getCapacity();
        int seatsPerRow = 16;

        if (capacity % seatsPerRow != 0) {
            throw new RuntimeException(
                    "Screen capacity must be divisible by 16");
        }

        int totalRows = capacity / seatsPerRow;

        List<Seat> seats = new java.util.ArrayList<>();

        for (int row = 0; row < totalRows; row++) {

            String rowLabel = String.valueOf((char) ('A' + row));

            for (int seatNumber = 1;
                 seatNumber <= seatsPerRow;
                 seatNumber++) {

                Seat seat = new Seat();

                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(seatNumber);
                seat.setSeatType(SeatType.REGULAR);
                seat.setScreen(screen);

                seats.add(seat);
            }
        }

        List<Seat> savedSeats = seatRepository.saveAll(seats);

        return savedSeats.stream()
                .map(this::mapToResponse)
                .toList();
    }

}

