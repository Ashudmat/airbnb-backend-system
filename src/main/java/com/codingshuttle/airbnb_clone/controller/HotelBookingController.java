package com.codingshuttle.airbnb_clone.controller;

import com.codingshuttle.airbnb_clone.advice.ApiResponse;
import com.codingshuttle.airbnb_clone.dtos.BookingDtoRequest;
import com.codingshuttle.airbnb_clone.dtos.BookingDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.GuestRequestDto;
import com.codingshuttle.airbnb_clone.service.BookingService;
import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/booking")
    public ResponseEntity<BookingDtoResponse> initiateBooking(@RequestBody BookingDtoRequest bookingDtoRequest) {
        return ResponseEntity.ok(bookingService.initiateBooking(bookingDtoRequest));
    }

    @PostMapping("/{bookingId}/guests")
    public ResponseEntity<ApiResponse<String>> addGuests(@PathVariable Long bookingId, @RequestBody GuestRequestDto requestDto) {
        bookingService.addGuests(bookingId, requestDto);
        return ResponseEntity.ok(new ApiResponse<>("Guests added successfully")
        );
    }

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<Map<String,String>> initiatePayment(@PathVariable Long bookingId) throws StripeException {
        String sessionUrl = bookingService.initiatePayment(bookingId);
        return ResponseEntity.ok(Map.of("sessionUrl", sessionUrl));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId) throws StripeException {
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
    }
}
