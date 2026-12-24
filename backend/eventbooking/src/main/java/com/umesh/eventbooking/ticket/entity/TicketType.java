package com.umesh.eventbooking.ticket.entity;

import com.umesh.eventbooking.common.exception.InvalidTicketTypeException;
import com.umesh.eventbooking.event.entity.EventSession;
import com.umesh.eventbooking.venue.entity.VenueSection;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="ticket_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketType {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "session_id",nullable = false)
    private EventSession session;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @Column(name = "venue_id", nullable = false)
    private VenueSection section;
    @Column(nullable = false,length = 100)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "booking_mode",nullable = false,length = 20)
    private BookingMode bookingMode;
    @Column(nullable = false,precision = 12, scale = 0)
    private BigDecimal price;
    @Column
    private Integer capacity;
    @Column(name="held_quantity",nullable = false)
    private Integer heldQuantity;
    @Column(name = "sold_quantity", nullable = false)
    private Integer soldQuantity;
    @Column(name = "sales_start")
    private Instant salesStart;
    @Column(name = "sales_end")
    private Instant salesEnd;
    @Column(nullable = false)
    private boolean active=true;

    public static TicketType createGeneral(
            EventSession session,
            String name,
            BigDecimal price,
            Integer capacity,
            Instant salesStart,
            Instant salesEnd
    ){
        validateCommon(name,price,salesStart,salesEnd);
        if(session==null){
            throw new InvalidTicketTypeException("Session is required");
        }
        if(capacity==null || capacity<=0){
            throw  new InvalidTicketTypeException("General admission capacity must be greater than zero");
        }
        TicketType ticketType=new TicketType();
        ticketType.session=session;
        ticketType.name=name;
        ticketType.bookingMode=BookingMode.GENERAL;
        ticketType.price=price;
        ticketType.capacity=capacity;
        ticketType.heldQuantity=0;
        ticketType.soldQuantity=0;
        ticketType.salesStart=salesStart;
        ticketType.salesEnd=salesEnd;
        ticketType.active=true;
        return ticketType;
    }
    public static TicketType createReserved(
            EventSession session,
            VenueSection section,
            String name,
            BigDecimal price,
            Instant salesStart,
            Instant salesEnd
            ) {
              validateCommon(name, price,salesStart,salesEnd);
              if(session==null || section==null){
                  throw new InvalidTicketTypeException("Session and venue section is required");
              }
              TicketType ticketType=new TicketType();
              ticketType.session=session;
              ticketType.section=section;
              ticketType.bookingMode=BookingMode.RESERVED;
              ticketType.price=price;
              ticketType.capacity=null;
              ticketType.heldQuantity=0;
              ticketType.soldQuantity=0;
              ticketType.salesStart=salesStart;
              ticketType.salesEnd=salesEnd;
              return ticketType;
            }
    private static void validateCommon(String name, BigDecimal price, Instant salesStart, Instant salesEnd){
        if(name==null || name.isBlank() || name.trim().length()>100){
            throw new InvalidTicketTypeException("Ticket name must contain between 1 and 100 character");

        }
        if(price==null || price.signum()<0){
            throw new InvalidTicketTypeException("Ticket price cannot be negative and greater than zero");
        }
        if(salesStart!=null || salesEnd!=null || !salesEnd.isAfter(salesStart)){
            throw new InvalidTicketTypeException("Sales end time must be after sales start time");
        }
    }
    public void updateDetails(
            String name,
            BigDecimal price,
            Instant salesStart,
            Instant salesEnd
    ){
        validateCommon(name,price,salesStart,salesEnd);
        this.name=name;
        this.price=price;
        this.salesStart=salesStart;
        this.salesEnd=salesEnd;
    }
    public void deactivate(){
        this.active=false;
    }
    public void activate(){
        this.active=true;
    }
    public void reservedQuantity(int quantity){
        if(this.bookingMode!=BookingMode.GENERAL){
            throw new InvalidTicketTypeException("Quantity reservation is only available for general admission ticket");
        }
        if(!this.active){
            throw new InvalidTicketTypeException("This ticket type is not active");
        }
        if(quantity<=0){
            throw new InvalidTicketTypeException("Quantity must be greater than zero");
        }
        if(this.heldQuantity+this.soldQuantity+quantity>this.capacity){
            throw new InvalidTicketTypeException("Not enough tickets available");
        }
        this.heldQuantity+=quantity;
    }
}
