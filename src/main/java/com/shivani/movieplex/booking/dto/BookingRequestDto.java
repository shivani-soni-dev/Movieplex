
package com.shivani.movieplex.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record BookingRequestDto(

        @NotBlank(message = "Customer name is required")
        String customerName,

        @NotBlank(message = "Customer email is required")
        @Email(message = "Enter a valid email address")
        String customerEmail,

        @NotNull(message = "Showtime ID is required")
        @Positive(message = "Showtime ID must be positive")
        Long showTimeId,

        @NotEmpty(message = "Select at least one seat")
        List<@NotNull @Positive Long> showSeatIds

) {
}
