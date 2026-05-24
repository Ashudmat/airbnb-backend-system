package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.RoomDto;
import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.Room;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.exceptions.ResourceNotFoundException;
import com.codingshuttle.airbnb_clone.repository.HotelRepository;
import com.codingshuttle.airbnb_clone.repository.RoomRepository;
import com.codingshuttle.airbnb_clone.service.InventoryService;
import com.codingshuttle.airbnb_clone.service.RoomService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static com.codingshuttle.airbnb_clone.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;
    private final HotelRepository hotelRepository;
    private final InventoryService inventoryService;

    @Override
    @Transactional
    public RoomDto createNewRoom(Long hotelId, RoomDto roomDto) {
        log.info("Creating room with room id {}", roomDto.getId());

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));

        Room room = modelMapper.map(roomDto, Room.class);
        room.setHotel(hotel);
        roomRepository.save(room);

        log.info("Created room with room id {}", room.getId());

        if(hotel.getActive()){
            log.info("Creating inventories for Room with room id {}", room.getId());
            inventoryService.initializeRoomForAYear(room);
        }

        return modelMapper.map(room, RoomDto.class);
    }

    @Override
    public List<RoomDto> getAllRoomsInHotel(Long hotelId) {
        log.info("Getting all rooms in hotel with id {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));

        return hotel.getRooms().stream()
                .map((element) -> modelMapper.map(element, RoomDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public RoomDto getRoomById(Long roomId) {
        log.info("Getting room with room id {}", roomId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with room id " + roomId + " not found"));
        return modelMapper.map(room,RoomDto.class);
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {
        log.info("Deleting room with room id {}", roomId);

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with room id " + roomId + " not found"));
        roomRepository.delete(room);

    }

    @Override
    @Transactional
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto) {
        log.info("Updating room with room id {}", roomId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with room id " + roomId + " not found"));

        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new AccessDeniedException("You are not the owner of this room");
        }

        modelMapper.map(roomDto, Room.class);
        room.setId(roomId);

        roomRepository.save(room);
        log.info("Updated room with room id {}", roomId);

        return modelMapper.map(room, RoomDto.class);

        //TODO: if inventory or price is updated,then update the inventory for this room

    }
}
