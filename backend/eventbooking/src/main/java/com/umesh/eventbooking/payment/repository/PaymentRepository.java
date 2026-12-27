package com.umesh.eventbooking.payment.repository;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import com.umesh.eventbooking.payment.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment , Long> {
   List<Payment> findByBookingId(Long bookingId);
   Optional<Payment> findByIdAndBookingId(Long paymentId , Long bookingId);
   Optional<Payment> findByIdempotencyKey(String idempotencyKey);
   Optional<Payment> findByProviderAndTransactionReference(
           String provider,
           String transactionReference
   );
   List<Payment> findByBookingIdAndStatus(
           Long bookingId,
           BookingStatus status
   );
   @Lock(LockModeType.PESSIMISTIC_WRITE)
   @Query("SELECT p FROM payments p WHERE p.id= :paymentId")
   Optional<Payment> findByIdForUpdate(
           @Param("payment_id") Long paymentId
   );
}
