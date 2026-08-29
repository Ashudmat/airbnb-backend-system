package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.entities.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByIdAndHotelId(Long roomId, Long hotelId);
}
