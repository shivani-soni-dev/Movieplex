
package com.shivani.movieplex.booking.service;

import com.shivani.movieplex.booking.dto.BookingRequestDto;
import com.shivani.movieplex.booking.dto.BookingResponseDto;
import com.shivani.movieplex.booking.pdf.BookingPdfService;
import com.shivani.movieplex.booking.repository.BookingRepository;
import com.shivani.movieplex.booking.repository.BookingSeatRepository;
import com.shivani.movieplex.booking.schema.Booking;
import com.shivani.movieplex.booking.schema.BookingSeat;
import com.shivani.movieplex.booking.schema.BookingStatus;
import com.shivani.movieplex.common.exception.SeatAlreadyBookedException;
import com.shivani.movieplex.movie.service.S3Service;
import com.shivani.movieplex.payment.repository.PaymentRepository;
import com.shivani.movieplex.payment.schema.Payment;
import com.shivani.movieplex.payment.schema.PaymentStatus;
import com.shivani.movieplex.payment.service.PaymentService;
import com.shivani.movieplex.showseat.repository.ShowSeatRepository;
import com.shivani.movieplex.showseat.schema.ShowSeat;
import com.shivani.movieplex.showtime.repository.ShowTimeRepository;
import com.shivani.movieplex.showtime.schema.ShowTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final ShowTimeRepository showTimeRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final S3Service s3Service;
    private final BookingPdfService bookingPdfService;

    public BookingResponseDto createBooking(BookingRequestDto requestDto) {

        // 1. Find the showtime
        ShowTime showTime = showTimeRepository.findById(requestDto.showTimeId())
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        // 2. Remove duplicate IDs from the request
        List<Long> requestedSeatIds = requestDto.showSeatIds()
                .stream()
                .distinct()
                .toList();

        if (requestedSeatIds.isEmpty()) {
            throw new RuntimeException("Please select at least one seat");
        }

        // 3. Lock and fetch selected seats
        //seat locking is good
        List<ShowSeat> selectedSeats =
                showSeatRepository.findSeatsForUpdate(
                        requestedSeatIds,
                        showTime.getId()
                );

        // 4. Validate that all requested seats belong to this showtime
        if (selectedSeats.size() != requestedSeatIds.size()) {
            throw new RuntimeException(
                    "One or more selected seats are invalid"
            );
        }

        // 5. Check seat availability
        boolean alreadyBooked = selectedSeats.stream()
                .anyMatch(seat -> Boolean.TRUE.equals(seat.getBooked()));

        if (alreadyBooked) {
            throw new SeatAlreadyBookedException(
                    "One or more selected seats are already booked"
            );
        }

        // 6. Calculate amount on the backend
        BigDecimal totalAmount = showTime.getTicketPrice()
                .multiply(BigDecimal.valueOf(selectedSeats.size()));

        // 7. Create booking
        Booking booking = new Booking();

        booking.setBookingReference(
                "MOV-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        booking.setCustomerName(requestDto.customerName());
        booking.setCustomerEmail(requestDto.customerEmail());
        booking.setShowTime(showTime);
        booking.setTotalSeats(selectedSeats.size());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.PENDING);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(3));

        Booking savedBooking = bookingRepository.save(booking);

        // 8. Link selected seats to this booking
        List<BookingSeat> bookingSeats = selectedSeats.stream()
                .map(showSeat -> {
                    BookingSeat bookingSeat = new BookingSeat();
                    bookingSeat.setBooking(savedBooking);
                    bookingSeat.setShowSeat(showSeat);
                    return bookingSeat;
                })
                .toList();

        bookingSeatRepository.saveAll(bookingSeats);

        // 9. Mark seats unavailable while payment is pending
        selectedSeats.forEach(showSeat -> showSeat.setBooked(true));

        showSeatRepository.saveAll(selectedSeats);

        // 10. Return booking response
        return mapToResponse(savedBooking, selectedSeats);
    }

    private BookingResponseDto mapToResponse(
            Booking booking,
            List<ShowSeat> selectedSeats
    ) {

        ShowTime showTime = booking.getShowTime();
        PaymentStatus paymentStatus = paymentRepository
                .findByBooking_Id(booking.getId())
                .stream()
                .map(Payment::getStatus)
                .findFirst()
                .orElse(null);

        List<String> seatNames = selectedSeats.stream()
                .map(showSeat ->
                        showSeat.getSeat().getRowLabel()
                                + showSeat.getSeat().getSeatNumber()
                )
                .toList();

        return BookingResponseDto.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .customerName(booking.getCustomerName())
                .customerEmail(booking.getCustomerEmail())
                .showTimeId(showTime.getId())
                .movieTitle(showTime.getMovie().getTitle())
                .moviePosterUrl(
                        showTime.getMovie().getPosterKey() != null
                                ? s3Service.getPosterUrl(showTime.getMovie().getPosterKey())
                                : null
                )
                .cinemaName(showTime.getScreen().getCinema().getName())
                .screenName(showTime.getScreen().getName())
                .selectedSeats(seatNames)
                .totalSeats(booking.getTotalSeats())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .paymentStatus(paymentStatus)
                .createdAt(booking.getCreatedAt())
                .showDate(booking.getShowTime().getShowDate())
                .startTime(booking.getShowTime().getStartTime())
                .endTime(booking.getShowTime().getEndTime())
                .build();
    }


    @Transactional(readOnly = true)
    public BookingResponseDto getBookingByReference(String bookingReference) {

        Booking booking = bookingRepository
                .findByBookingReference(bookingReference)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBooking_Id(booking.getId());

        List<ShowSeat> selectedSeats = bookingSeats.stream()
                .map(BookingSeat::getShowSeat)
                .toList();

        return mapToResponse(booking, selectedSeats);
    }

    // cancel booking


    public BookingResponseDto cancelBooking(String bookingReference) {

        Booking existingBooking = bookingRepository
                .findByBookingReference(bookingReference)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        //good use of pessimistic locking
        Booking booking = bookingRepository
                .findByIdForUpdate(existingBooking.getId())
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "This booking cannot be cancelled");
        }

        if (booking.getStatus() == BookingStatus.PENDING
                && !booking.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Booking has expired");
        }

        // Refund only for confirmed bookings
        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            Payment successfulPayment = paymentRepository
                    .findByBooking_Id(booking.getId())
                    .stream()
                    .filter(payment ->
                            payment.getStatus() == PaymentStatus.SUCCESS)
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException("Successful payment not found"));

            paymentService.refundPayment(
                    successfulPayment.getTransactionId());
        }

        // Find booking seats
        List<BookingSeat> bookingSeats =
                bookingSeatRepository.findByBooking_Id(booking.getId());

        List<Long> showSeatIds = bookingSeats.stream()
                .map(bookingSeat -> bookingSeat.getShowSeat().getId())
                .toList();

        // Lock selected show seats
        List<ShowSeat> selectedSeats = showSeatRepository.findSeatsForUpdate(
                showSeatIds,
                booking.getShowTime().getId());

        if (selectedSeats.size() != showSeatIds.size()) {
            throw new RuntimeException("Could not find all booked seats");
        }

        // Release seats
        selectedSeats.forEach(showSeat -> showSeat.setBooked(false));

        showSeatRepository.saveAll(selectedSeats);

        // Mark any pending payment attempts as failed
        List<Payment> payments =
                paymentRepository.findByBooking_Id(booking.getId());

        payments.stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PENDING)
                .forEach(payment -> payment.setStatus(PaymentStatus.FAILED));

        paymentRepository.saveAll(payments);

       // Cancel booking
        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);
        return mapToResponse(booking, selectedSeats);
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingHistory(String customerEmail) {

        List<Booking> bookings = bookingRepository
                .findByCustomerEmailOrderByCreatedAtDesc(customerEmail);

        return bookings.stream()
                .map(booking -> {

                    List<BookingSeat> bookingSeats =
                            bookingSeatRepository.findByBooking_Id(booking.getId());

                    List<ShowSeat> selectedSeats = bookingSeats.stream()
                            .map(BookingSeat::getShowSeat)
                            .toList();

                    return mapToResponse(booking, selectedSeats);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingHistoryByStatus(
            String customerEmail,
            BookingStatus status
    ) {

        List<Booking> bookings = bookingRepository
                .findByCustomerEmailAndStatusOrderByCreatedAtDesc(
                        customerEmail,
                        status
                );

        return bookings.stream()
                .map(booking -> {

                    List<BookingSeat> bookingSeats =
                            bookingSeatRepository.findByBooking_Id(booking.getId());

                    List<ShowSeat> selectedSeats = bookingSeats.stream()
                            .map(BookingSeat::getShowSeat)
                            .toList();

                    return mapToResponse(booking, selectedSeats);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] downloadTicket(String bookingReference) {

        Booking booking = bookingRepository
                .findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        return bookingPdfService.generateTicket(booking);
    }


}
