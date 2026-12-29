
package com.shivani.movieplex.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequestDto(

        @NotBlank(message = "Booking reference is required")
        String bookingReference,

        @NotBlank(message = "Payment method is required")
        String paymentMethod

) {}
