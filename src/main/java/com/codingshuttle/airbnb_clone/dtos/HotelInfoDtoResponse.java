package com.codingshuttle.airbnb_clone.dtos;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class HotelInfoDtoResponse {
    HotelDto hotel;
    List<RoomDto> room;
}
