package com.codingshuttle.airbnb_clone.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class HotelSearchRequest {
    String city;
    LocalDate startDate;
    LocalDate endDate;
    Integer roomsCount;
    Integer page = 0;
    Integer size = 10;
}
