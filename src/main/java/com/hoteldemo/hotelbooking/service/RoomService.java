package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.request.RoomRequest;
import com.hoteldemo.hotelbooking.dto.response.RoomResponse;
import com.hoteldemo.hotelbooking.enums.RoomStatus;

import java.util.List;

public interface RoomService {
    
    RoomResponse createRoom(RoomRequest request);
    
    RoomResponse getRoomById(Long id);
    
    List<RoomResponse> getAllRooms();
    
    List<RoomResponse> getRoomsByHotelId(Long hotelId);
    
    List<RoomResponse> getAvailableRoomsByHotelId(Long hotelId);
    
    RoomResponse updateRoom(Long id, RoomRequest request);
    
    RoomResponse updateRoomStatus(Long id, RoomStatus status);
    
    void deleteRoom(Long id);
}
