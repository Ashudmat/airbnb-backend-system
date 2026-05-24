package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.entities.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {

}
