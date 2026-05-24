package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.HotelMinPrice;
import com.codingshuttle.airbnb_clone.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByOwner(User owner);
}
