package com.umesh.eventbooking.payment.service;

import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.booking.entity.BookingItem;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import com.umesh.eventbooking.booking.repository.BookingItemRepository;
import com.umesh.eventbooking.booking.repository.BookingRepository;
import com.umesh.eventbooking.common.exception.InvalidPaymentException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.payment.entity.Payment;
import com.umesh.eventbooking.payment.entity.PaymentStatus;
import com.umesh.eventbooking.payment.repository.PaymentRepository;
import com.umesh.eventbooking.ticket.entity.BookingMode;
import com.umesh.eventbooking.ticket.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Formattable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentConfirmationService {
    private  final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketTypeRepository ticketTypeRepository;
    @Transactional
    public void confirmPayment(Long paymentId, String providerReference){
        Payment payment=paymentRepository.findByIdForUpdate(paymentId).orElseThrow(()->new InvalidPaymentException("Payment record not found"));
        if(payment.getStatus()== PaymentStatus.SUCCEEDED){
            if(!providerReference.equals(payment.getTransactionReference())) {
                throw new InvalidPaymentException("Payment reference not found");
            }
            return;
        }
        if(payment.getStatus()!=PaymentStatus.PENDING){
            throw new InvalidPaymentException("Payment is not pending");
        }
        Long bookingId=payment.getBooking().getId();
        Booking booking=bookingRepository.findByIdForUpdate(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking not found"));
        if(booking.getStatus()!= BookingStatus.PENDING_PAYMENT){
            throw new InvalidPaymentException("Booking is not waiting payment");
        }
        List<BookingItem> items=bookingItemRepository.findByBookingIdOrderByIdAsc(bookingId);
        if(booking.getStatus()!=BookingStatus.PENDING_PAYMENT){
            payment.markRefundPending(providerReference);
        }
        if(booking.getExpiresAt()!=null && !booking.getExpiresAt().isAfter(Instant.now())){
            for(BookingItem item: items){
                ticketTypeRepository.releaseGeneralAdmission(item.getTicketType().getId(),item.getQuantity(), BookingMode.GENERAL);

            }
            booking.expire();
            payment.markRefundPending(providerReference);
            return;
        }
        for(BookingItem item:items){
            int updatedRows=ticketTypeRepository.confirmGeneralAdmission(
                    item.getTicketType().getId(),
                    item.getQuantity()
            );
            if(updatedRows==0){
                throw new InvalidPaymentException("Unable to confirm ticket inventory");
            }
        }
        payment.markSucceeded(providerReference);
        booking.confirm();
    }
}
