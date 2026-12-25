package com.umesh.eventbooking.booking.entity;
import com.umesh.eventbooking.common.exception.InvalidBookingException;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.users.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(name = "booking_reference",length = 50, nullable = false)
    private String bookingReference;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "session_id",nullable = false)
    private EventSession session;
    @OneToMany(mappedBy = "booking", fetch = FetchType.LAZY)
    List<BookingItem> items=new ArrayList<>();
    @Enumerated(EnumType.STRING)
    @Column( nullable = false,length = 30)
    private BookingStatus status=BookingStatus.PENDING_PAYMENT;
    @Column(name = "total_amount",precision = 12,scale = 2, nullable = false)
    private BigDecimal totalAmount;
    @Column(name = "expires_at")
    private Instant expiresAt;
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public static Booking create(
            String bookingReference,
            User user,
            EventSession session,
            BigDecimal totalAmount,
            Instant expiresAt
    ){
        if(bookingReference==null || bookingReference.isBlank()){
            throw new InvalidBookingException("Booking reference is required");
        }
        if(user==null || session==null){
            throw new InvalidBookingException("User and event session is required");
        }
        if(totalAmount==null || totalAmount.signum()<0){
            throw new InvalidBookingException("Booking amount cannot be negative");
        }
        if(expiresAt==null || !expiresAt.isAfter(Instant.now())){
            throw new InvalidBookingException("Booking expire must be in future");
        }
        Booking booking=new Booking();
        booking.bookingReference=bookingReference;
        booking.user=user;
        booking.session=session;
        booking.totalAmount=totalAmount;
        booking.expiresAt=expiresAt;
        booking.status=BookingStatus.PENDING_PAYMENT;
        return booking;
    }
    public void confirm(){
        if(this.status!=BookingStatus.PENDING_PAYMENT){
            throw new InvalidBookingException("Only pending booking can be confirmed");
        }
        if(!this.expiresAt.isAfter(Instant.now())){
            throw new InvalidBookingException("Booking has expired");
        }
        this.status=BookingStatus.CONFIRMED;
        this.expiresAt=null;
    }
    public void expire(){
        if(this.status!=BookingStatus.PENDING_PAYMENT){
            throw new InvalidBookingException("Only pending booking can expired");
        }
        this.status=BookingStatus.EXPIRED;
    }
    public void cancel(){
        if(this.status!=BookingStatus.PENDING_PAYMENT && this.status!=BookingStatus.CONFIRMED){
            throw  new InvalidBookingException("This booking cannot be cancelled");
        }
        this.status=BookingStatus.CANCELED;
        this.expiresAt=null;
    }
    public void addItem(BookingItem item){
        this.items.add(item);
    }

}
