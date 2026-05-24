package com.codingshuttle.airbnb_clone.service;

import com.codingshuttle.airbnb_clone.dtos.BookingDtoRequest;
import com.codingshuttle.airbnb_clone.dtos.BookingDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.GuestRequestDto;
import com.codingshuttle.airbnb_clone.dtos.HotelReportDto;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    BookingDtoResponse initiateBooking(BookingDtoRequest bookingDtoRequest);
    void addGuests(Long bookingId, GuestRequestDto requestDto);

    String initiatePayment(Long bookingId) throws StripeException;

    void capturePayment(Event event);

    void cancelBooking(Long bookingId) throws StripeException;

    List<BookingDtoResponse> getAllBookingsByHotelId(Long hotelId);

    HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate);
}
