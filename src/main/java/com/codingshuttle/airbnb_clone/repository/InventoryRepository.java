package com.codingshuttle.airbnb_clone.repository;

import com.codingshuttle.airbnb_clone.entities.Hotel;
import com.codingshuttle.airbnb_clone.entities.Inventory;
import com.codingshuttle.airbnb_clone.entities.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Query("""
    SELECT i
    FROM Inventory i
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    AND (i.totalCount - i.bookedCount - i.reservedCount) >= :roomsCount
    AND i.closed = false
    """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockAvailableInventory(
            @Param(("roomId")) Long roomId,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount")Integer roomsCount
    );

    @Query("""
    SELECT i
    FROM Inventory i
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    AND (i.totalCount - i.bookedCount ) >= :roomsCount
    AND i.closed = false
    """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockReservedInventory(
            @Param(("roomId")) Long roomId,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount")Integer roomsCount
    );

    @Modifying
    @Query("""
    UPDATE Inventory i
    SET i.reservedCount = i.reservedCount - :roomsCount, i.bookedCount = i.bookedCount + :roomsCount
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    AND (i.totalCount - i.bookedCount) >= :roomsCount
    AND i.reservedCount >= :roomsCount
    AND i.closed = false
    """)
    void confirmPayment(
            @Param(("roomId")) Long roomId,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate,
            @Param("roomsCount")Integer roomsCount
    );

    @Modifying
    @Query("""
    UPDATE Inventory i
    SET i.bookedCount = i.bookedCount - :roomsCount
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    AND i.bookedCount >= :roomsCount
    AND i.closed = false
    """)
    void cancelBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );


    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);


    List<Inventory> findByRoomOrderByDate(Room room);

    @Modifying
    @Query("""
    UPDATE Inventory i
    SET i.surgeFactor = :surgeFactor,
        i.closed = :closed
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    """)
    void updateInventory(@Param("roomId") Long roomId,
                                    @Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate,
                                    @Param("closed") boolean closed,
                                    @Param("surgeFactor") BigDecimal surgeFactor
    );

    @Query("""
    SELECT i
    FROM Inventory i
    WHERE i.room.id = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> getInventoryAndLockBeforeUpdate(Long roomId, LocalDate startDate, LocalDate endDate);
}

