package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.RoomDto;
import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.Room;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.enums.Role;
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
        //log.info("Creating room with room id {}", roomDto.getId());
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));
        checkHotelOwnership(hotel);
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
    public void deleteRoomById(Long hotelId, Long roomId) {
        log.info("Deleting room {} from hotel {}", roomId, hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));
        checkHotelOwnership(hotel);
        Room room = roomRepository.findByIdAndHotelId(roomId, hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with id " + roomId + " not found in hotel with id " + hotelId));
        roomRepository.delete(room);
    }

    @Override
    @Transactional
    public RoomDto updateRoomById(Long hotelId, Long roomId, RoomDto roomDto) {
        log.info("Updating room {} of hotel {}", roomId, hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));
        checkHotelOwnership(hotel);
        Room room = roomRepository.findByIdAndHotelId(roomId, hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with id " + roomId + " not found in hotel with id " + hotelId));
        modelMapper.map(roomDto, room);
        room.setId(roomId);
        log.info("Updated room with room id {}", roomId);
        return modelMapper.map(room, RoomDto.class);
        //TODO: if inventory or price is updated,then update the inventory for this room
    }

    private void checkHotelOwnership(Hotel hotel) {
        User currentUser = getCurrentUser();
        if (currentUser.getRoles().contains(Role.ADMIN)) {
            return;
        }
        log.info(currentUser.getId().toString());
        log.info(hotel.getOwner().getId().toString());
        if (!currentUser.getId().equals(hotel.getOwner().getId())) {throw new AccessDeniedException("You are not the owner of this hotel");}
    }
}
