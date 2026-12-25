package com.umesh.eventbooking.booking.Controller;

import com.umesh.eventbooking.booking.dto.BookingCreateRequest;
import com.umesh.eventbooking.booking.dto.BookingResponse;
import com.umesh.eventbooking.booking.service.BookingService;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/booking")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingCreateRequest request, @AuthenticationPrincipal UserPrincipal principal){
        BookingResponse response=bookingService.createBooking(principal.getUser().getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long bookingId, @AuthenticationPrincipal UserPrincipal principal){
        BookingResponse response=bookingService.getBookingById(bookingId,principal.getUser().getUserId());
        return ResponseEntity.ok(response);
    }
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getMyBookings(@AuthenticationPrincipal UserPrincipal userPrincipal){
        List<BookingResponse> responses=bookingService.getMyBookings(userPrincipal.getUser().getUserId());
        return ResponseEntity.ok(responses);
    }
    @PostMapping("/{bookingId}/cancel")
  public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long bookingId, @AuthenticationPrincipal UserPrincipal principal){
        BookingResponse response=bookingService.cancelBooking(principal.getUser().getUserId(), bookingId);
        return ResponseEntity.ok(response);
  }
}
