package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.*;
import com.codingshuttle.airbnb_clone.entities.Inventory;
import com.codingshuttle.airbnb_clone.entities.Room;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.enums.Role;
import com.codingshuttle.airbnb_clone.exceptions.ResourceNotFoundException;
import com.codingshuttle.airbnb_clone.repository.HotelMinPriceRepository;
import com.codingshuttle.airbnb_clone.repository.InventoryRepository;
import com.codingshuttle.airbnb_clone.repository.RoomRepository;
import com.codingshuttle.airbnb_clone.service.InventoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static com.codingshuttle.airbnb_clone.util.AppUtils.getCurrentUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final RoomRepository roomRepository;

    @Override
    public void initializeRoomForAYear(Room room) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusYears(1);
        List<Inventory> list = new ArrayList<>();
        for (; !today.isAfter(endDate); today = today.plusDays(1)) {
            list.add(Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .date(today)
                    .price(BigDecimal.ONE)
                    .city(room.getHotel().getCity())
                    .bookedCount(0)
                    .reservedCount(0)
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(room.getTotalCount())
                    .closed(false)
                    .build());
        }
        inventoryRepository.saveAll(list);
    }

    @Override
    public Page<HotelPriceDto> searchHotels(HotelSearchRequest hotelSearchRequest) {
        Pageable pageable = PageRequest.of(hotelSearchRequest.getPage(), hotelSearchRequest.getSize());
        Long dateCount = ChronoUnit.DAYS.between(hotelSearchRequest.getStartDate(), hotelSearchRequest.getEndDate()) + 1;
        Page<HotelPriceDto> hotelPage = hotelMinPriceRepository.findHotelsWithAvailableInventory(
                hotelSearchRequest.getCity(),
                hotelSearchRequest.getStartDate(),
                hotelSearchRequest.getEndDate(),
                hotelSearchRequest.getRoomsCount(),
                dateCount,
                pageable
                );
        return hotelPage;
    }

    @Override
    public List<InventoryDto> getAllInventoryByRoom(Long roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() ->
                new ResourceNotFoundException("Room not found for ID: " + roomId));
        User user = getCurrentUser();
        if(!user.getRoles().contains(Role.ADMIN) && !user.getId().equals(room.getHotel().getOwner().getId())){
            throw new AccessDeniedException("User does not belong to this room ID: " + roomId);
        }
        List<Inventory> inventories = inventoryRepository.findByRoomOrderByDate(room);
        return inventories.stream()
                .map(inventory -> modelMapper.map(inventory, InventoryDto.class))
                .toList();
    }

    @Override
    @Transactional
    public void updateInventoryByRoom(Long roomId, UpdateInventoryRequestDto requestDto) {
        Room room = roomRepository.findById(roomId).orElseThrow(() ->
                new ResourceNotFoundException("Room not found for ID: " + roomId));
        User user = getCurrentUser();
        log.info("Current User ID: {}", user.getId());
        log.info("Room ID: {}", room.getId());
        log.info("Hotel ID: {}", room.getHotel().getId());
        log.info("Hotel Owner ID: {}", room.getHotel().getOwner().getId());
        if(!user.getRoles().contains(Role.ADMIN) && !user.getId().equals(room.getHotel().getOwner().getId())){
            log.info(user.getId().toString());
            log.info(room.getHotel().getOwner().getId().toString());
            throw new AccessDeniedException("User does not belong to this room ID: " + roomId);
        }
        inventoryRepository.getInventoryAndLockBeforeUpdate(roomId,requestDto.getStartDate(),requestDto.getEndDate());
        inventoryRepository.updateInventory(roomId,requestDto.getStartDate(),requestDto.getEndDate(),
                requestDto.getClosed(),requestDto.getSurgeFactor());
    }

}

