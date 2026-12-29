
package com.shivani.movieplex.payment.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentSimulationRequestDto(

        @NotNull(message = "Payment outcome is required")
        PaymentOutcome outcome

) {

    public enum PaymentOutcome {
        SUCCESS,
        FAILED
    }
}
