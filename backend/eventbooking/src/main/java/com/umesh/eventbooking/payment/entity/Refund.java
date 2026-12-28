package com.umesh.eventbooking.payment.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

public class Refund {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "payment_id",nullable = false)
    private Payment payment;
    @Column(name ="refund_reference",nullable = false,unique = true,length = 100)
    private String refundReference;
    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 30)
    private RefundStatus status=RefundStatus.PENDING;
    @Column(length = 300)
    private String reason;
    @CreationTimestamp
    @Column(nullable = false,updatable = false)
    private Instant createdAt;
    private Instant completedAt;

    public static  Refund create(Payment payment,String refundReference,BigDecimal amount,String reason){
        if(payment==null){
            throw new IllegalArgumentException("Payment is required");
        }

        if (refundReference == null || refundReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Refund reference is required"
            );
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Refund amount must be positive"
            );
        }
        Refund refund = new Refund();
        refund.payment = payment;
        refund.refundReference = refundReference;
        refund.amount = amount;
        refund.reason = reason;

        return refund;
    }

}
