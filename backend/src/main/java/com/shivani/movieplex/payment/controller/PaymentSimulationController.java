
package com.shivani.movieplex.payment.controller;

import com.shivani.movieplex.payment.dto.PaymentResponseDto;
import com.shivani.movieplex.payment.dto.PaymentSimulationRequestDto;
import com.shivani.movieplex.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments/simulation")
@RequiredArgsConstructor
@Profile("local-payment")
public class PaymentSimulationController {

    private final PaymentService paymentService;

    @PostMapping("/{transactionId}")
    public ResponseEntity<PaymentResponseDto> simulatePayment(
            @PathVariable String transactionId,
            @Valid @RequestBody PaymentSimulationRequestDto requestDto) {

        PaymentResponseDto response =
                paymentService.simulatePayment(
                        transactionId, requestDto);

        return ResponseEntity.ok(response);
    }
}
