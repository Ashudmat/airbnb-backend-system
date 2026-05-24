package com.codingshuttle.airbnb_clone.service;

import com.codingshuttle.airbnb_clone.dtos.HotelPriceDto;
import com.codingshuttle.airbnb_clone.dtos.HotelSearchRequest;
import com.codingshuttle.airbnb_clone.dtos.InventoryDto;
import com.codingshuttle.airbnb_clone.dtos.UpdateInventoryRequestDto;
import com.codingshuttle.airbnb_clone.entities.Room;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InventoryService {
    void initializeRoomForAYear(Room room);

    Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest);

    List<InventoryDto> getAllInventoryByRoom(Long roomId);

    void updateInventoryByRoom(Long roomId, UpdateInventoryRequestDto requestDto);
}
