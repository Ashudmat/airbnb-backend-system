package com.codingshuttle.airbnb_clone.controller;

import com.codingshuttle.airbnb_clone.dtos.HotelDto;
import com.codingshuttle.airbnb_clone.dtos.HotelInfoDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.HotelPriceDto;
import com.codingshuttle.airbnb_clone.dtos.HotelSearchRequest;
import com.codingshuttle.airbnb_clone.service.HotelService;
import com.codingshuttle.airbnb_clone.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/hotels")
public class HotelBrowseController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @PostMapping("/search")
    public ResponseEntity<Page<HotelPriceDto>> searchHotels(@RequestBody HotelSearchRequest hotelSearchRequest) {
        Page<HotelPriceDto> page = inventoryService.searchHotels(hotelSearchRequest);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDtoResponse> getHotelDetails(@PathVariable Long hotelId){
        return ResponseEntity.ok(hotelService.getHotelDetailsById(hotelId));
    }


}
