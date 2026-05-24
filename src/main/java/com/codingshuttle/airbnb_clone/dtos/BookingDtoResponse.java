package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.entities.Guest;
import com.codingshuttle.airbnb_clone.enums.BookingStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class BookingDtoResponse {
    private Long id;
    private Integer roomsCount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BookingStatus status;
    private Set<GuestDto> guest;
    private BigDecimal totalAmount;
}
