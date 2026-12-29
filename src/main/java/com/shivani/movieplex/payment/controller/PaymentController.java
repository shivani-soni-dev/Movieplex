
package com.shivani.movieplex.payment.controller;

import com.shivani.movieplex.payment.dto.PaymentRequestDto;
import com.shivani.movieplex.payment.dto.PaymentResponseDto;
import com.shivani.movieplex.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponseDto> initiatePayment(
            @Valid @RequestBody PaymentRequestDto requestDto) {

        PaymentResponseDto response =
                paymentService.initiatePayment(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
