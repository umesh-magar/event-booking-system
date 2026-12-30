package com.umesh.eventbooking.payment.repository;

import com.umesh.eventbooking.payment.entity.Refund;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund,Long> {
    @Query(
            """
                    SELECT COALESCE(SUM(r.amount),0)
                    FROM Refund r 
                    where r.payment.id = :paymentId
                    AND r.status IN('PNDING','PROCESSING','SUCCEEDED')
                    """
    )
    BigDecimal calculateReservedRefundAmount(
            @Param("paymentId") Long paymentId
    );
    List<Refund> findByPaymentId(Long paymentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r FROM refund r 
            JOIN FETCH r.payment
            WHERE r.id = :refundId
            """)
    Optional<Refund> findByIdForUpdate(@Param("refundId") Long refundId);
}
