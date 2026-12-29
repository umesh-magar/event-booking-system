package com.umesh.eventbooking.payment.repository;

import com.umesh.eventbooking.payment.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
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
}
