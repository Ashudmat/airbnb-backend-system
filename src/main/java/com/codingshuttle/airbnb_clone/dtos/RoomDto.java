package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.entities.Hotel;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomDto {
    private Long id;

    private Long hotelId;

    private String type;

    private BigDecimal basePrice;

    private String[] photos;

    private String[] amenities;

    private Integer capacity;

    private Integer totalCount;
}
