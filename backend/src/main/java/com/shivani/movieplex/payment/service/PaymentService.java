
package com.shivani.movieplex.payment.service;

import com.shivani.movieplex.booking.repository.BookingRepository;
import com.shivani.movieplex.booking.repository.BookingSeatRepository;
import com.shivani.movieplex.booking.schema.Booking;
import com.shivani.movieplex.booking.schema.BookingSeat;
import com.shivani.movieplex.booking.schema.BookingStatus;
import com.shivani.movieplex.payment.dto.PaymentRequestDto;
import com.shivani.movieplex.payment.dto.PaymentResponseDto;
import com.shivani.movieplex.payment.dto.PaymentSimulationRequestDto;
import com.shivani.movieplex.payment.gateway.PaymentGateway;
import com.shivani.movieplex.payment.gateway.PaymentGatewayResult;
import com.shivani.movieplex.payment.repository.PaymentRepository;
import com.shivani.movieplex.payment.schema.Payment;
import com.shivani.movieplex.payment.schema.PaymentStatus;
import com.shivani.movieplex.showseat.repository.ShowSeatRepository;
import com.shivani.movieplex.showseat.schema.ShowSeat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentGateway paymentGateway;

    // initiate payment
    public PaymentResponseDto initiatePayment(
            PaymentRequestDto requestDto) {

        Booking existingBooking = bookingRepository
                .findByBookingReference(requestDto.bookingReference())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(existingBooking.getId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Payment can only be initiated for pending bookings");
        }

        if (!booking.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Booking has expired");
        }


        Payment payment = new Payment();

        payment.setTransactionId(
                "PAY-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(
                requestDto.paymentMethod().toUpperCase());
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    private PaymentResponseDto mapToResponse(Payment payment) {

        return PaymentResponseDto.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .bookingReference(
                        payment.getBooking().getBookingReference())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .build();
    }


    // confirm payment
    public PaymentResponseDto confirmPayment(
            String transactionId,
            String gatewayPaymentId) {

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(payment.getBooking().getId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        // Check payment status after acquiring booking lock
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Payment is not in pending state");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Booking is not valid");
        }

        if (!booking.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Booking has expired");
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setGatewayPaymentId(gatewayPaymentId);

        booking.setStatus(BookingStatus.CONFIRMED);

        paymentRepository.save(payment);
        bookingRepository.save(booking);

        return mapToResponse(payment);
    }




    // payment failure
    public PaymentResponseDto failPayment(String transactionId) {

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

//        Booking booking = payment.getBooking();

        // booking lock
        Booking booking = bookingRepository
                .findByIdForUpdate(payment.getBooking().getId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Booking is not in pending state");
        }
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Payment is not in pending state");
        }

        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBooking_Id(booking.getId());

        List<Long> showSeatIds = bookingSeats.stream()
                .map(bookingSeat -> bookingSeat.getShowSeat().getId())
                .toList();

        List<ShowSeat> showSeats = showSeatRepository.findSeatsForUpdate(
                showSeatIds, booking.getShowTime().getId());

        if (showSeats.size() != showSeatIds.size()) {
            throw new RuntimeException(
                    "Could not find all booked seats");
        }

        showSeats.forEach(showSeat -> showSeat.setBooked(false));

        showSeatRepository.saveAll(showSeats);

        payment.setStatus(PaymentStatus.FAILED);
        booking.setStatus(BookingStatus.FAILED);

        paymentRepository.save(payment);
        bookingRepository.save(booking);

        return mapToResponse(payment);
    }


    // refund payment
    public PaymentResponseDto refundPayment(String transactionId) {

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(payment.getBooking().getId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new RuntimeException(
                    "Only successful payments can be refunded");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Only confirmed bookings can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);

        paymentRepository.save(payment);

        return mapToResponse(payment);
    }

    // Simulate payment through the configured gateway
    public PaymentResponseDto simulatePayment(
            String transactionId,
            PaymentSimulationRequestDto requestDto) {

        Payment payment = paymentRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Payment is not in pending state");
        }

        boolean successful =
                requestDto.outcome()
                        == PaymentSimulationRequestDto.PaymentOutcome.SUCCESS;

        PaymentGatewayResult result =
                paymentGateway.processPayment(successful);

        if ("SUCCESS".equals(result.status())) {
            return confirmPayment(
                    transactionId,
                    result.providerPaymentId());
        }

        return failPayment(transactionId);
    }




}
