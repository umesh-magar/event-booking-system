package com.umesh.eventbooking.payment.mapper;

import com.umesh.eventbooking.payment.dto.RefundResponseDto;
import com.umesh.eventbooking.payment.entity.Refund;
import org.springframework.stereotype.Component;

@Component
public class RefundMapper {
    public RefundResponseDto toResponse(Refund refund){
        return  new RefundResponseDto(
                refund.getId(),
                refund.getPayment().getId(),
                refund.getRefundReference(),
                refund.getAmount(),
                refund.getStatus(),
                refund.getReason(),
                refund.getCreatedAt(),
                refund.getCompletedAt()
        );
    }
}
