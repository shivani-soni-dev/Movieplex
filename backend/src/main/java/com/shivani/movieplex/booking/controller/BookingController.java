
package com.shivani.movieplex.booking.controller;

import com.shivani.movieplex.booking.dto.BookingRequestDto;
import com.shivani.movieplex.booking.dto.BookingResponseDto;
import com.shivani.movieplex.booking.schema.BookingStatus;
import com.shivani.movieplex.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(
            @Valid @RequestBody BookingRequestDto requestDto
    ) {
        BookingResponseDto response =
                bookingService.createBooking(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/{bookingReference}")
    public ResponseEntity<BookingResponseDto> getBookingByReference(
            @PathVariable String bookingReference
    ) {
        BookingResponseDto response =
                bookingService.getBookingByReference(bookingReference);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/{bookingReference}/cancel")
    public ResponseEntity<BookingResponseDto> cancelBooking(
            @PathVariable String bookingReference
    ) {
        BookingResponseDto response =
                bookingService.cancelBooking(bookingReference);

        return ResponseEntity.ok(response);
    }

    // booking history
    @GetMapping("/history")
    public ResponseEntity<List<BookingResponseDto>> getBookingHistory(
            @RequestParam String customerEmail,
            @RequestParam(required = false) BookingStatus status
    ) {

        List<BookingResponseDto> response;

        if (status == null) {
            response = bookingService.getBookingHistory(customerEmail);
        } else {
            response = bookingService.getBookingHistoryByStatus(
                    customerEmail,
                    status
            );
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{bookingReference}/ticket")
    public ResponseEntity<byte[]> downloadTicket(
            @PathVariable String bookingReference) {

        byte[] pdf = bookingService.downloadTicket(bookingReference);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Moviplex-Ticket-" + bookingReference + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/concurrent-bookings")
    public ResponseEntity<BookingResponseDto> testConcurrentBooking(
            @RequestBody BookingRequestDto request) {

        BookingResponseDto response =
                bookingService.createBooking(request);

        return ResponseEntity.ok(response);
    }


}
