package com.umesh.eventbooking.payment.entity;

import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.sql.Ref;
import java.time.Instant;
@Entity
@Table(name = "refunds")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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
    public void markProcessing(){
        if(status!=RefundStatus.PENDING){
            throw new InvalidPaymentException("Refund is not pending");
        }
        this.status=RefundStatus.PROCESSING;
    }
    public void markSucceed(){
        if(this.status!=RefundStatus.PROCESSING){
            throw new InvalidPaymentException("Refund is not processing");
        }
        this.status=RefundStatus.SUCCEEDED;
        this.completedAt = Instant.now();
    }
    public void markFailed(){
        if(status!=RefundStatus.PROCESSING){
            throw  new InvalidPaymentException("Refund is not processing");
        }
        this.status=RefundStatus.FAILED;
        this.completedAt=Instant.now();
    }

    public void requireManualAction(){
    if(status!=RefundStatus.REQUIRES_MANUAL_ACTION){
        throw  new InvalidPaymentException("Refund cannot require manual action");
    }
    this.status=RefundStatus.REQUIRES_MANUAL_ACTION;
    }
    public void markRequiresManualAction(){
        if(this.status!=RefundStatus.PENDING && this.status!= RefundStatus.PROCESSING){
            throw new InvalidPaymentException("Refund cannot equire manual action");
        }
        this.status=RefundStatus.REQUIRES_MANUAL_ACTION;
    }



}
