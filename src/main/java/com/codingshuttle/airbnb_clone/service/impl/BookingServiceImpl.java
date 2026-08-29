package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.*;
import com.codingshuttle.airbnb_clone.entities.*;
import com.codingshuttle.airbnb_clone.enums.BookingStatus;
import com.codingshuttle.airbnb_clone.enums.RefundStatus;
import com.codingshuttle.airbnb_clone.enums.Role;
import com.codingshuttle.airbnb_clone.exceptions.ResourceNotFoundException;
import com.codingshuttle.airbnb_clone.repository.BookingRepository;
import com.codingshuttle.airbnb_clone.repository.HotelRepository;
import com.codingshuttle.airbnb_clone.repository.InventoryRepository;
import com.codingshuttle.airbnb_clone.repository.RoomRepository;
import com.codingshuttle.airbnb_clone.service.BookingService;
import com.codingshuttle.airbnb_clone.service.CheckoutService;
import com.codingshuttle.airbnb_clone.strategy.PricingService;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.codingshuttle.airbnb_clone.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final CheckoutService checkoutService;
    private final PricingService pricingService;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    @Transactional
    public BookingDtoResponse initiateBooking(BookingDtoRequest bookingDtoRequest) {
        Hotel hotel = hotelRepository.findById(bookingDtoRequest.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with ID: " + bookingDtoRequest.getHotelId() + " not found"));

        Room room = roomRepository.findById(bookingDtoRequest.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room with room ID: " + bookingDtoRequest.getRoomId() + " not found"));

        List<Inventory> inventoryList = inventoryRepository.findAndLockAvailableInventory(bookingDtoRequest.getRoomId(),
                bookingDtoRequest.getCheckInDate(),
                bookingDtoRequest.getCheckOutDate(),
                bookingDtoRequest.getRoomsCount());


        //check if the locked inventories is equal to number of days
        long daysCount = ChronoUnit.DAYS.between(bookingDtoRequest.getCheckInDate(),
                bookingDtoRequest.getCheckOutDate()) + 1;

        if(inventoryList.size() != daysCount){
            throw new IllegalStateException("Room is not available anymore");
        }

        BigDecimal totalAmount = inventoryList.stream()
                .map(inventory -> pricingService.calculateDynamicPrice(inventory))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(BigDecimal.valueOf(bookingDtoRequest.getRoomsCount()));

        //Reserve the room and update the reservedCount
        for (Inventory inventory : inventoryList) {
            inventory.setReservedCount(inventory.getReservedCount() + bookingDtoRequest.getRoomsCount());
        }
        inventoryRepository.saveAll(inventoryList);

        User user = getCurrentUser();

        Booking booking = Booking.builder()
                .hotel(hotel)
                .room(room)
                .roomsCount(bookingDtoRequest.getRoomsCount())
                .checkInDate(bookingDtoRequest.getCheckInDate())
                .checkOutDate(bookingDtoRequest.getCheckOutDate())
                .amount(totalAmount)
                .user(user)
                .status(BookingStatus.RESERVED)
                .refundStatus(RefundStatus.NOT_APPLICABLE)
                .build();

        booking = bookingRepository.save(booking);
        return modelMapper.map(booking,BookingDtoResponse.class);
    }

    @Override
    @Transactional
    public void addGuests(Long bookingId, GuestRequestDto guestRequestDto) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        User user = getCurrentUser();

        if(!user.getId().equals(booking.getUser().getId())){
            throw new AccessDeniedException("Booking does not belong to this user with ID: " + bookingId);
        }
        if(hasBookingExpired(booking)){
            throw new RuntimeException("Booking has already expired");
        }
        if (!BookingStatus.RESERVED.equals(booking.getStatus())) {
            throw new RuntimeException("Guests can only be added for RESERVED bookings");
        }

        Set<Guest> guests = guestRequestDto.getGuests()
                .stream()
                .map(dto -> {

                    Guest guest = new Guest();

                    guest.setName(dto.getName());
                    guest.setAge(dto.getAge());
                    guest.setGender(dto.getGender());
                    guest.setBooking(booking);
                    return guest;

                }).collect(Collectors.toSet());

        booking.getGuests().clear();
        booking.getGuests().addAll(guests);
        booking.setStatus(BookingStatus.GUESTS_ADDED);
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public String initiatePayment(Long bookingId) throws StripeException {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->
                new RuntimeException("Booking not found with ID: " + bookingId));

        User user = getCurrentUser();

        if(!user.getId().equals(booking.getUser().getId())){
            throw new AccessDeniedException("Booking does not belong to this user with ID: " + bookingId);
        }
        if(hasBookingExpired(booking)){
            throw new RuntimeException("Booking has already expired");
        }
        if(!BookingStatus.GUESTS_ADDED.equals(booking.getStatus())){
            throw new RuntimeException("Payment can only be initiated after guests are added");
        }

        String sessionUrl =  checkoutService.getCheckoutSession(booking,
                frontendUrl+"/payments/success", frontendUrl+"/payments/failure");

        booking.setStatus(BookingStatus.PAYMENT_PENDING);
        bookingRepository.save(booking);

        return sessionUrl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {
        if("checkout.session.completed".equals(event.getType())){
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);

            if(session == null) return;

            String sessionId = session.getId();
            Booking booking = bookingRepository.findByPaymentSessionId(sessionId).orElseThrow(() ->
                    new ResourceNotFoundException("Booking not found for session ID: " + sessionId));

            inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),
                    booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomsCount());

            inventoryRepository.confirmPayment(booking.getRoom().getId()
                    ,booking.getCheckInDate(), booking.getCheckOutDate(),booking.getRoomsCount());

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            log.info("Successfully confirmed booking for booking with ID: {}", booking.getId());
        }
        else{
            log.warn("Unhandled Event Type : {}",event.getType());
        }

    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) throws StripeException {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->
                new RuntimeException("Booking not found with ID: " + bookingId));

        User user = getCurrentUser();

        if(!user.getId().equals(booking.getUser().getId())){
            throw new AccessDeniedException("Booking does not belong to this user with ID: " + bookingId);
        }
        if(hasBookingExpired(booking)){
            throw new RuntimeException("Booking has already expired");
        }
        if(!BookingStatus.CONFIRMED.equals(booking.getStatus())){
            throw new RuntimeException("Only confirmed booking can be cancelled");
        }
        if (RefundStatus.REFUNDED.equals(booking.getRefundStatus())) {
            throw new RuntimeException("Booking has already been refunded");
        }

        inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),
                booking.getCheckInDate(),booking.getCheckOutDate(),booking.getRoomsCount());

        inventoryRepository.cancelBooking(booking.getRoom().getId()
                ,booking.getCheckInDate(), booking.getCheckOutDate(),booking.getRoomsCount());

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setRefundStatus(RefundStatus.PENDING);
        bookingRepository.save(booking);

        //handle refund
        try {
            Session session = Session.retrieve(booking.getPaymentSessionId());
            RefundCreateParams refundCreateParams =
                    RefundCreateParams.builder()
                            .setPaymentIntent(session.getPaymentIntent())
                            .build();
            Refund refund = Refund.create(refundCreateParams);
            booking.setRefundId(refund.getId());
            booking.setRefundStatus(RefundStatus.REFUNDED);
            booking.setRefundedAt(LocalDateTime.now());
            bookingRepository.save(booking);

        } catch (StripeException e) {
            booking.setRefundStatus(RefundStatus.FAILED);
            bookingRepository.save(booking);
            throw e;
        }
    }

    @Override
    public List<BookingDtoResponse> getAllBookingsByHotelId(Long hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() ->
                new ResourceNotFoundException("Hotel not found with ID: "+ hotelId));

        User user = getCurrentUser();

        if(!user.getRoles().contains(Role.ADMIN) && !user.equals(hotel.getOwner())){
            throw new AccessDeniedException("Booking does not belong to this user with ID: " + hotelId);
        }

        List<Booking> bookings = bookingRepository.findByHotel(hotel);

        return bookings.stream()
                .map(booking -> modelMapper.map(booking,BookingDtoResponse.class))
                .collect(Collectors.toList());
    }

    @Override
    public HotelReportDto getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() ->
                new ResourceNotFoundException("Hotel not found with ID: "+ hotelId));

        User user = getCurrentUser();

        if(!user.getRoles().contains(Role.ADMIN) && !user.equals(hotel.getOwner())){
            throw new AccessDeniedException("Booking does not belong to this user with ID: " + hotelId);
        }
        LocalDateTime startDateTime = startDate.atTime(LocalTime.MIN);
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository.findByHotelAndCreatedAtBetween(hotel, startDateTime, endDateTime);

        long totalConfirmedBooking = bookings.stream()
                .filter(booking -> booking.getStatus().equals(BookingStatus.CONFIRMED))
                .count();

        BigDecimal totalRevenue = bookings.stream()
                .filter(booking -> booking.getStatus().equals(BookingStatus.CONFIRMED))
                .map(booking -> booking.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageRevenue = totalRevenue.divide(BigDecimal.valueOf(totalConfirmedBooking),
                RoundingMode.HALF_UP);
        return new HotelReportDto(totalConfirmedBooking,totalRevenue,averageRevenue);
    }

    public boolean hasBookingExpired(Booking booking) {
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }

}
