package com.umesh.eventbooking.payment.entity;

import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(name = "booking_id", nullable = false)
    private Booking booking;
    @Column(name = "transaction_uuid", length = 100)
    private String transactionUuid;
    @Column(nullable = false,length = 50)
    private String provider;
    @Column(name = "transaction_reference", length = 255)
    private String transactionReference;
    @Column(name = "idempotency_key", nullable = false,unique = true,length = 100)
    private String idempotencyKey;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false,length = 3)
    private String currency = "NPR";
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 30)
    private PaymentStatus status=PaymentStatus.CREATED;
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "paid_at")
    private Instant paidAt;

    public static  Payment create(
            Booking booking,
            String provider,
            String idempotencyKey,
            BigDecimal amount,
            String currency
    ){
        if(booking==null){
            throw new InvalidPaymentException("Booking is required");
        }
        if(provider==null || provider.isBlank()){
            throw new InvalidPaymentException("Payment provider is required");
        }
        if(idempotencyKey==null || idempotencyKey.isBlank()){
            throw  new InvalidPaymentException("Idempotency key is required");
        }
        if(amount==null || amount.signum()<=0){
            throw new InvalidPaymentException("Payment amount must be greater than zero");
        }
        if(currency==null || !currency.matches("[A-Z]{3}")){
            throw new InvalidPaymentException("Invalid payment currency");
        }
        Payment payment= new Payment();
        payment.booking=booking;
        payment.provider=provider;
        payment.idempotencyKey=idempotencyKey;
        payment.amount=amount;
        payment.currency=currency;
        return payment;
    }
    public void markPending(String transactionReference){
        if(this.status!=PaymentStatus.CREATED){
            throw new InvalidPaymentException("Only newly created payment can become pending");
        }
        if(transactionReference==null || transactionReference.isBlank()){
            throw  new InvalidPaymentException("Transaction reference is required");
        }
        this.transactionReference=transactionReference;
        this.status= PaymentStatus.PENDING;
    }
    public void markSucceeded(String providerReference){
        if(status==PaymentStatus.SUCCEEDED){
            return;
        }
        if(this.status!=PaymentStatus.PENDING){
            throw  new InvalidPaymentException("Only pending payments can succeeded");
        }
        if(providerReference==null || providerReference.isBlank()){
            throw new InvalidPaymentException("Provider reference is required");
        }
        this.transactionReference=providerReference;
        this.status=PaymentStatus.SUCCEEDED;
        this.paidAt= Instant.now();
    }
    public void markFailed(){
        if(this.status!=PaymentStatus.PENDING){
            throw new InvalidPaymentException("Only pending payments can failed");
        }
        this.status=PaymentStatus.FAILED;
    }
    public void cancel(){
        if( this.status !=PaymentStatus.CREATED || this.status!=PaymentStatus.PENDING){
            throw new InvalidPaymentException("This ayment cannot be cancelled");
        }
        this.status=PaymentStatus.CANCEL;
    }
    public void markRefundPending(String providerReference){
        if(status==PaymentStatus.REFUND_PENDING){
            if(!providerReference.equals(transactionReference)){
                throw new InvalidPaymentException("Payment reference does not match");
            }
            return;
        }
        if(status!=PaymentStatus.PENDING){
            throw new InvalidPaymentException("Payment is not pending");
        }
        if(providerReference==null|| providerReference.isBlank()){
            throw new InvalidPaymentException("Provider reference is required");
        }
        this.transactionReference=providerReference;
        this.status=PaymentStatus.REFUND_PENDING;
        this.paidAt=Instant.now();
    }
}
