
package com.shivani.movieplex.seat.service;

import com.shivani.movieplex.screen.schema.Screen;
import com.shivani.movieplex.screen.service.ScreenService;
import com.shivani.movieplex.screen.repository.ScreenRepository;
import com.shivani.movieplex.seat.dto.SeatRequestDto;
import com.shivani.movieplex.seat.dto.SeatResponseDto;
import com.shivani.movieplex.seat.repository.SeatRepository;
import com.shivani.movieplex.seat.schema.Seat;
import com.shivani.movieplex.seat.schema.SeatType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenService screenService;
    private final ScreenRepository screenRepository;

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

        return mapToResponse(seatRepository.save(seat));
    }

    // Add seats in bulk
    @Transactional
    public List<SeatResponseDto> addSeatInBulk(List<SeatRequestDto> requestDtos) {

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

        return seatRepository
                .findByScreen_IdOrderByRowLabelAscSeatNumberAsc(screenId)
                .stream()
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

        return mapToResponse(seatRepository.save(seat));
    }

    // Delete seat (soft delete)
    public void deleteSeat(Long id) {

        Seat seat = findById(id);
        seat.setDeletedAt(LocalDateTime.now());

        seatRepository.save(seat);
    }

    // Generate seats for one screen
    @Transactional
    public List<SeatResponseDto> generateSeatsForScreen(Long screenId) {

        Screen screen = screenService.findById(screenId);

        return generateSeats(screen);
    }

    // Generate seats for all active screens
    @Transactional
    public List<SeatResponseDto> generateSeatsForAllScreens() {

        List<Screen> screens =
                screenRepository.findByActiveTrueAndDeletedAtIsNull();

        List<SeatResponseDto> generatedSeats = new ArrayList<>();

        for (Screen screen : screens) {

            List<Seat> existingSeats =
                    seatRepository.findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
                            screen.getId()
                    );

            // Skip screens that already have seats
            if (!existingSeats.isEmpty()) {
                continue;
            }

            generatedSeats.addAll(generateSeats(screen));
        }

        return generatedSeats;
    }

    // Dynamic auditorium-style seat generation
    private List<SeatResponseDto> generateSeats(Screen screen) {

        int capacity = screen.getCapacity();

        if (capacity < 1 || capacity > 250) {
            throw new RuntimeException(
                    "Invalid capacity for screen ID: " + screen.getId()
            );
        }

        List<Seat> existingSeats =
                seatRepository.findByScreen_IdOrderByRowLabelAscSeatNumberAsc(
                        screen.getId()
                );

        if (!existingSeats.isEmpty()) {
            throw new RuntimeException(
                    "Seats already exist for screen ID: " + screen.getId()
            );
        }

        int totalRows = Math.max(6, (int) Math.ceil(capacity / 12.0));

        double[] weights = new double[totalRows];
        double totalWeight = 0;

        for (int i = 0; i < totalRows; i++) {
            weights[i] = 0.75 + (0.5 * i / (totalRows - 1));
            totalWeight += weights[i];
        }

        int[] seatsPerRow = new int[totalRows];
        double[] fractions = new double[totalRows];

        int assignedSeats = 0;

        for (int i = 0; i < totalRows; i++) {

            double exactSeats = capacity * weights[i] / totalWeight;

            seatsPerRow[i] = (int) Math.floor(exactSeats);
            fractions[i] = exactSeats - seatsPerRow[i];

            assignedSeats += seatsPerRow[i];
        }

        while (assignedSeats < capacity) {

            int bestRow = 0;

            for (int i = 1; i < totalRows; i++) {
                if (fractions[i] > fractions[bestRow]) {
                    bestRow = i;
                }
            }

            seatsPerRow[bestRow]++;
            fractions[bestRow] = -1;
            assignedSeats++;
        }

        List<Seat> newSeats = new ArrayList<>();

        for (int row = 0; row < totalRows; row++) {

            String rowLabel = String.valueOf((char) ('A' + row));

            SeatType seatType;

            if (row == totalRows - 1) {
                seatType = SeatType.RECLINER;
            } else if (row == totalRows - 2) {
                seatType = SeatType.PREMIUM;
            } else {
                seatType = SeatType.REGULAR;
            }

            for (int seatNumber = 1;
                 seatNumber <= seatsPerRow[row];
                 seatNumber++) {

                Seat seat = new Seat();
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(seatNumber);
                seat.setSeatType(seatType);
                seat.setScreen(screen);

                newSeats.add(seat);
            }
        }

        return seatRepository.saveAll(newSeats)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}
