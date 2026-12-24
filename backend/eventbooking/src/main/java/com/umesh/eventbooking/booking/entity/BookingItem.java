package com.umesh.eventbooking.booking.entity;

import com.umesh.eventbooking.ticket.entity.TicketType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
@Entity
@Table(name = "booking_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private  Long bookingId;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "booking_id", nullable = false)
    private Booking booking;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @Column(name = "ticket_type_id", nullable = false)
    private TicketType ticketType;
    @Column(nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(name = "sub_total", precision = 12, scale = 2)
    private BigDecimal subTotal;

    public static BookingItem create(Booking booking, TicketType ticketType, Integer quantity){
        if(booking==null || ticketType==null){
            throw new IllegalArgumentException("Booking and ticket are required");
        }
        if(quantity==null || quantity<=0){
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        BigDecimal unitPrice=ticketType.getPrice();
        BigDecimal subTotal=unitPrice.multiply(BigDecimal.valueOf(quantity));
        BookingItem bookingItem=new BookingItem();
        bookingItem.booking=booking;
        bookingItem.ticketType=ticketType;
        bookingItem.quantity=quantity;
        bookingItem.unitPrice=unitPrice;
        bookingItem.subTotal=subTotal;
        return bookingItem;
    }

}
