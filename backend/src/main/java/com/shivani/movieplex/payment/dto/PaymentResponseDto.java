
package com.shivani.movieplex.payment.dto;

import com.shivani.movieplex.payment.schema.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record PaymentResponseDto(
        Long id,
        String transactionId,
        String bookingReference,
        BigDecimal amount,
        String paymentMethod,
        PaymentStatus status,
        LocalDateTime createdAt
) {}
