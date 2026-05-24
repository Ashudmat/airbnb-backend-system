package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.entities.Hotel;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class HotelPriceDto {
    private Hotel hotel;
    private Double price;
}
