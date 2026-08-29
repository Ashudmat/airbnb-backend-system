package com.codingshuttle.airbnb_clone.service.impl;

import com.codingshuttle.airbnb_clone.dtos.HotelDto;
import com.codingshuttle.airbnb_clone.dtos.HotelInfoDtoResponse;
import com.codingshuttle.airbnb_clone.dtos.RoomDto;
import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.Room;
import com.codingshuttle.airbnb_clone.entities.User;
import com.codingshuttle.airbnb_clone.enums.Role;
import com.codingshuttle.airbnb_clone.exceptions.ResourceNotFoundException;
import com.codingshuttle.airbnb_clone.repository.HotelRepository;
import com.codingshuttle.airbnb_clone.service.HotelService;
import com.codingshuttle.airbnb_clone.service.InventoryService;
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
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    public final ModelMapper modelMapper;
    private final InventoryService inventoryService;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Creating a new hotel with name: {}", hotelDto.getName());
        User currentUser = getCurrentUser();

        log.info("Creating hotel: {}", hotelDto.getName());

        log.info("Current logged-in user ID: {}", currentUser.getId());

        log.info("Current logged-in user email: {}", currentUser.getEmail());

        log.info("Current logged-in user roles: {}", currentUser.getRoles());
        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        hotel.setActive(false);
        hotel.setOwner(getCurrentUser());
        hotelRepository.save(hotel);
        log.info("Created hotel with ID: {}", hotel.getId());

        log.info("Created hotel owner ID: {}", hotel.getOwner().getId());
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(Long hotelId) {
        log.info("Getting hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() ->
                new ResourceNotFoundException("Hotel with ID: " + hotelId + " not found"));
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto updateHotelById(Long hotelId, HotelDto hotelDto) {
        log.info("Updating hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() ->
                new ResourceNotFoundException("Hotel with ID: " + hotelId + " not found"));
        checkHotelManagementAccess(hotel);
        modelMapper.map(hotelDto, hotel);
        hotel.setId(hotelId);
        hotel = hotelRepository.save(hotel);
        log.info("Updated hotel with ID: {}", hotelId);
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Transactional
    public void deleteHotelById(Long hotelId) {
        log.info("Deleting hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() ->
                new ResourceNotFoundException("Hotel with ID: " + hotelId + " not found"));
        checkHotelManagementAccess(hotel);
        hotelRepository.delete(hotel);
    }

    @Override
    public void activateHotel(Long hotelId) {
        log.info("Activating hotel with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with ID: " + hotelId + " not found"));
        checkHotelManagementAccess(hotel);
        hotel.setActive(true);
        hotelRepository.save(hotel);
        for (Room room : hotel.getRooms()) {
            log.info("Initializing Inventories for room with ID: {}", room.getId());
            inventoryService.initializeRoomForAYear(room);
        }
        log.info("Creating Inventories for hotel with ID: {}", hotelId);

    }

    @Override
    public HotelInfoDtoResponse getHotelDetailsById(Long hotelId) {
        log.info("Getting hotel details with ID: {}", hotelId);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel with ID: " + hotelId + " not found"));
        HotelDto hotelDto = modelMapper.map(hotel, HotelDto.class);
        List<RoomDto>  roomsDto = hotel.getRooms()
                .stream()
                .map((element) -> modelMapper.map(element, RoomDto.class))
                .toList();
        return new HotelInfoDtoResponse(hotelDto, roomsDto);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        log.info("Getting all your hotels");
        User user = getCurrentUser();
        List<Hotel> hotelList;
        if (user.getRoles().contains(Role.ADMIN)) {
            hotelList = hotelRepository.findAll();
        } else {
            hotelList = hotelRepository.findByOwner(user);
        }
        return hotelList.stream()
                .map((element) -> modelMapper.map(element, HotelDto.class))
                .collect(Collectors.toList());
    }

    private void checkHotelManagementAccess(Hotel hotel) {
        User currentUser = getCurrentUser();
        if (currentUser.getRoles().contains(Role.ADMIN)) {
            return;
        }
        if (!currentUser.getId().equals(hotel.getOwner().getId())) {
            throw new AccessDeniedException("You don't have permission to manage this hotel");
        }
    }
}
