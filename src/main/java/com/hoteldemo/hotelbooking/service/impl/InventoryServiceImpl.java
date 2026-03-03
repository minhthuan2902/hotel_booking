package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.response.AvailabilityResponse;
import com.hoteldemo.hotelbooking.entity.Booking;
import com.hoteldemo.hotelbooking.entity.Hotel;
import com.hoteldemo.hotelbooking.entity.Room;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.enums.RoomStatus;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.exception.ResourceNotFoundException;
import com.hoteldemo.hotelbooking.repository.BookingRepository;
import com.hoteldemo.hotelbooking.repository.HotelRepository;
import com.hoteldemo.hotelbooking.repository.RoomRepository;
import com.hoteldemo.hotelbooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation của InventoryService sử dụng Booking-centric approach.
 * Phòng được coi là "còn trống" nếu KHÔNG có booking nào overlap trong khoảng ngày.
 * Không cần bảng Inventory riêng.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    @Override
    public boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        validateDateRange(checkIn, checkOut);
        
        // Phòng trống nếu KHÔNG có booking nào overlap
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
                roomId, checkIn, checkOut);
        
        boolean available = overlappingBookings.isEmpty();
        log.debug("Room {} availability from {} to {}: {}", roomId, checkIn, checkOut, available);
        
        return available;
    }

    @Override
    public boolean isRoomAvailableExcludingBooking(Long roomId, LocalDate checkIn, LocalDate checkOut, Long excludeBookingId) {
        validateDateRange(checkIn, checkOut);
        
        // Tìm booking overlap, loại trừ booking cụ thể (dùng khi đổi ngày)
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(
                roomId, checkIn, checkOut);
        
        // Loại bỏ booking đang exclude
        overlappingBookings = overlappingBookings.stream()
                .filter(b -> !b.getId().equals(excludeBookingId))
                .collect(Collectors.toList());
        
        return overlappingBookings.isEmpty();
    }

    @Override
    public AvailabilityResponse searchAvailability(Long hotelId, LocalDate checkIn, LocalDate checkOut, Integer numberOfGuests) {
        validateDateRange(checkIn, checkOut);
        
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND));
        
        long numberOfNights = ChronoUnit.DAYS.between(checkIn, checkOut);
        
        // Lấy tất cả phòng của hotel
        List<Room> allRooms = roomRepository.findByHotelId(hotelId);
        
        // Filter: chỉ lấy phòng AVAILABLE và không có booking overlap
        List<AvailabilityResponse.RoomAvailability> availableRooms = allRooms.stream()
                .filter(room -> room.getStatus() == RoomStatus.AVAILABLE)
                .filter(room -> numberOfGuests == null || room.getCapacity() >= numberOfGuests)
                .filter(room -> isRoomAvailable(room.getId(), checkIn, checkOut))
                .map(room -> mapToRoomAvailability(room, numberOfNights))
                .collect(Collectors.toList());
        
        log.info("Found {} available rooms at hotel {} from {} to {}", 
                availableRooms.size(), hotelId, checkIn, checkOut);
        
        return AvailabilityResponse.builder()
                .hotelId(hotel.getId())
                .hotelName(hotel.getName())
                .checkInDate(checkIn)
                .checkOutDate(checkOut)
                .numberOfNights((int) numberOfNights)
                .availableRooms(availableRooms)
                .build();
    }

    private void validateDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-in và check-out không được để trống");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-out phải sau ngày check-in");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-in không được trong quá khứ");
        }
    }

    private AvailabilityResponse.RoomAvailability mapToRoomAvailability(Room room, long numberOfNights) {
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(numberOfNights));
        
        return AvailabilityResponse.RoomAvailability.builder()
                .roomId(room.getId())
                .roomNumber(room.getRoomNumber())
                .roomCode(room.getRoomCode())
                .roomType(room.getRoomType().name())
                .capacity(room.getCapacity())
                .pricePerNight(room.getPrice())
                .totalPrice(totalPrice)
                .description(room.getDescription())
                .amenities(room.getAmenities())
                .build();
    }
}
