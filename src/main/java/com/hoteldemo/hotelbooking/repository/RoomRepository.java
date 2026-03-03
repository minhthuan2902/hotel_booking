package com.hoteldemo.hotelbooking.repository;

import com.hoteldemo.hotelbooking.entity.Room;
import com.hoteldemo.hotelbooking.enums.RoomStatus;
import com.hoteldemo.hotelbooking.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    Optional<Room> findByRoomCode(String roomCode);
    
    boolean existsByRoomCode(String roomCode);
    
    List<Room> findByHotelId(Long hotelId);
    
    List<Room> findByHotelIdAndStatus(Long hotelId, RoomStatus status);
    
    List<Room> findByStatus(RoomStatus status);
    
    List<Room> findByRoomType(RoomType roomType);
    
    List<Room> findByPriceLessThanEqual(BigDecimal price);
    
    List<Room> findByCapacityGreaterThanEqual(Integer capacity);
    
    boolean existsByHotelIdAndRoomNumber(Long hotelId, String roomNumber);
}
