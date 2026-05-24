package com.codingshuttle.airbnb_clone.dtos;

import com.codingshuttle.airbnb_clone.entities.HotelContactInfo;
import lombok.Data;

@Data
public class HotelDto {

    private Long id;

    private String name;

    private String city;

    private String[] photos;

    private String[] amenities;

    private HotelContactInfo contactInfo;

    private Boolean active;
}
