package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.request.RoomRequest;
import com.hoteldemo.hotelbooking.dto.response.RoomResponse;
import com.hoteldemo.hotelbooking.entity.Hotel;
import com.hoteldemo.hotelbooking.entity.Room;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.enums.RoomStatus;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.exception.ResourceNotFoundException;
import com.hoteldemo.hotelbooking.mapper.RoomMapper;
import com.hoteldemo.hotelbooking.repository.HotelRepository;
import com.hoteldemo.hotelbooking.repository.RoomRepository;
import com.hoteldemo.hotelbooking.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;

    @Override
    public RoomResponse createRoom(RoomRequest request) {
        // Verify hotel exists
        if (!hotelRepository.existsById(request.getHotelId())) {
            throw new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND);
        }
        
        // Check if room code already exists
        if (roomRepository.existsByRoomCode(request.getRoomCode())) {
            throw new BusinessException(ErrorCode.ROOM_CODE_EXISTS);
        }
        
        // Check if room number already exists in this hotel
        if (roomRepository.existsByHotelIdAndRoomNumber(request.getHotelId(), request.getRoomNumber())) {
            throw new BusinessException(ErrorCode.ROOM_ALREADY_EXISTS);
        }
        
        // Use reference instead of fetching full entity
        Hotel hotel = hotelRepository.getReferenceById(request.getHotelId());
        Room room = roomMapper.toEntity(request, hotel);
        Room savedRoom = roomRepository.save(room);
        
        return roomMapper.toResponse(savedRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.ROOM_NOT_FOUND));
        return roomMapper.toResponse(room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll()
                .stream()
                .map(roomMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getRoomsByHotelId(Long hotelId) {
        // Verify hotel exists
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND);
        }
        
        return roomRepository.findByHotelId(hotelId)
                .stream()
                .map(roomMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailableRoomsByHotelId(Long hotelId) {
        // Verify hotel exists
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND);
        }
        
        return roomRepository.findByHotelIdAndStatus(hotelId, RoomStatus.AVAILABLE)
                .stream()
                .map(roomMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.ROOM_NOT_FOUND));
        
        // Check if room number changed and if new number already exists
        if (!room.getRoomNumber().equals(request.getRoomNumber()) 
                && roomRepository.existsByHotelIdAndRoomNumber(room.getHotel().getId(), request.getRoomNumber())) {
            throw new BusinessException(ErrorCode.ROOM_ALREADY_EXISTS);
        }
        
        roomMapper.updateEntity(room, request);
        
        Room updatedRoom = roomRepository.save(room);
        return roomMapper.toResponse(updatedRoom);
    }

    @Override
    public RoomResponse updateRoomStatus(Long id, RoomStatus status) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.ROOM_NOT_FOUND));
        
        room.setStatus(status);
        Room updatedRoom = roomRepository.save(room);
        return roomMapper.toResponse(updatedRoom);
    }

    @Override
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.ROOM_NOT_FOUND));
        roomRepository.delete(room);
    }
}
