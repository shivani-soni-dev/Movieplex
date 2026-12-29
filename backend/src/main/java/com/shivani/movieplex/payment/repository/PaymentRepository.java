
package com.shivani.movieplex.payment.repository;

import com.shivani.movieplex.payment.schema.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByBooking_Id(Long bookingId);

    boolean existsByTransactionId(String transactionId);
}
