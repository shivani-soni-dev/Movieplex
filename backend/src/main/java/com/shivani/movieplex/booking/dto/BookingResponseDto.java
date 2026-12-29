
package com.shivani.movieplex.booking.dto;

import com.shivani.movieplex.booking.schema.BookingStatus;
import com.shivani.movieplex.payment.schema.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Builder
public record BookingResponseDto(

        Long id,
        String bookingReference,
        String customerName,
        String customerEmail,

        Long showTimeId,

        String movieTitle,
        String moviePosterUrl,

        String cinemaName,
        String screenName,

        LocalDate showDate,
        LocalTime startTime,
        LocalTime endTime,

        List<String> selectedSeats,

        Integer totalSeats,
        BigDecimal totalAmount,

        BookingStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt

) {
}

