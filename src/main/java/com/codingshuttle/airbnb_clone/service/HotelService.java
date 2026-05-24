package com.codingshuttle.airbnb_clone.service;

import com.codingshuttle.airbnb_clone.dtos.HotelDto;
import com.codingshuttle.airbnb_clone.dtos.HotelInfoDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.HotelReportDto;

import java.time.LocalDate;
import java.util.List;

public interface HotelService {

    HotelDto createNewHotel(HotelDto hotelDto);

    HotelDto getHotelById(Long hotelId);

    HotelDto updateHotelById(Long hotelId, HotelDto hotelDto);

    void deleteHotelById(Long hotelId);

    void activateHotel(Long hotelId);

    HotelInfoDtoResponse getHotelDetailsById(Long hotelId);

    List<HotelDto> getAllHotels();
}
