package com.umesh.eventbooking.payment.controller;

import com.umesh.eventbooking.payment.dto.RefundRequestDto;
import com.umesh.eventbooking.payment.dto.RefundResponseDto;
import com.umesh.eventbooking.payment.service.RefundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/payments")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RefundController {
    private  final RefundService refundService;
    @PostMapping("/{paymentId}/refunds")
    public ResponseEntity<RefundResponseDto > requestRefund(@PathVariable Long paymentId, @Valid @RequestBody RefundRequestDto requestDto){
        RefundResponseDto response=refundService.requestRefund(paymentId,requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{paymentId}/refunds")
    ResponseEntity<List<RefundResponseDto>> getRefunds(@PathVariable Long paymentId){
        List<RefundResponseDto> responseDtos=refundService.getRefunds(paymentId);
        return ResponseEntity.ok(responseDtos);
    }
    @PostMapping("/refunds/{refund}/process")
    ResponseEntity<RefundResponseDto> processRefund(@PathVariable Long refundId){
        RefundResponseDto responseDto=refundService.processRefund(refundId);
        return ResponseEntity.ok(responseDto);
    }

}
