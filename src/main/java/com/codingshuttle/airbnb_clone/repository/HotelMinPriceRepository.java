package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.dtos.HotelPriceDto;
import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice, Long> {
    @Query("""
    SELECT new com.codingshuttle.airbnb_clone.dtos.HotelPriceDto(i.hotel, AVG(i.price))
    FROM HotelMinPrice i
    WHERE i.hotel.city = :city
    AND i.date BETWEEN :startDate AND :endDate
    AND i.hotel.active = true
    AND i.availableRooms >= :roomsCount
    GROUP BY i.hotel
    """)
    Page<HotelPriceDto> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    HotelMinPrice findByHotelAndDate(Hotel hotel, LocalDate date);
}
