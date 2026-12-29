package com.shivani.movieplex.booking.scheduler;

import com.shivani.movieplex.booking.repository.BookingRepository;
import com.shivani.movieplex.booking.repository.BookingSeatRepository;
import com.shivani.movieplex.booking.schema.Booking;
import com.shivani.movieplex.booking.schema.BookingSeat;
import com.shivani.movieplex.booking.schema.BookingStatus;
import com.shivani.movieplex.payment.repository.PaymentRepository;
import com.shivani.movieplex.payment.schema.Payment;
import com.shivani.movieplex.payment.schema.PaymentStatus;
import com.shivani.movieplex.showseat.repository.ShowSeatRepository;
import com.shivani.movieplex.showseat.schema.ShowSeat;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PaymentRepository paymentRepository;

    // expire booking
    @Transactional
    @Scheduled(fixedRate = 60000)
    public void expireBookings() {

        List<Booking> expiredBookings =
                bookingRepository.findByStatusAndExpiresAtBefore(
                        BookingStatus.PENDING,
                        LocalDateTime.now()
                );

        for (Booking booking : expiredBookings) {

            // 1. Acquire database lock
            Booking lockedBooking = bookingRepository
                    .findByIdForUpdate(booking.getId())
                    .orElseThrow(() ->
                            new RuntimeException("Booking not found"));

            // 2. Verify booking status
            if (lockedBooking.getStatus() != BookingStatus.PENDING) {
                continue;
            }

            // 3. Verify expiry time again
            if (lockedBooking.getExpiresAt().isAfter(LocalDateTime.now())) {
                continue;
            }


            // 4. Find associated booking seats
            List<BookingSeat> bookingSeats =
                    bookingSeatRepository.findByBooking_Id(
                            lockedBooking.getId()
                    );

            // 5. Collect ShowSeat IDs
            List<Long> showSeatIds = bookingSeats.stream()
                    .map(bookingSeat -> bookingSeat.getShowSeat().getId())
                    .toList();

            if (showSeatIds.isEmpty()) {
                throw new RuntimeException(
                        "No seats found for expired booking"
                );
            }

            // 6. Lock ShowSeats
            List<ShowSeat> showSeats =
                    showSeatRepository.findSeatsForUpdate(
                            showSeatIds,
                            lockedBooking.getShowTime().getId()
                    );

            if (showSeats.size() != showSeatIds.size()) {
                throw new RuntimeException(
                        "Could not find all booked seats"
                );
            }

            // 7. Release seats
            showSeats.forEach(showSeat -> showSeat.setBooked(false));

            // 8. Expire booking
            lockedBooking.setStatus(BookingStatus.EXPIRED);

            List<Payment> payments =
                    paymentRepository.findByBooking_Id(lockedBooking.getId());

            payments.stream()
                    .filter(payment ->
                            payment.getStatus() == PaymentStatus.PENDING)
                    .forEach(payment ->
                            payment.setStatus(PaymentStatus.FAILED));

        }
    }

}