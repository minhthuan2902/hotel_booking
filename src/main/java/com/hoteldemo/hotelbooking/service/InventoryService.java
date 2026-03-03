package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.response.AvailabilityResponse;

import java.time.LocalDate;

/**
 * Service kiểm tra phòng trống dựa trên Booking (Booking-centric approach)
 * Không cần bảng Inventory riêng - chỉ check overlap với các booking hiện có
 */
public interface InventoryService {

    /**
     * Kiểm tra phòng còn trống trong khoảng ngày
     * @return true nếu không có booking nào overlap
     */
    boolean isRoomAvailable(Long roomId, LocalDate checkIn, LocalDate checkOut);

    /**
     * Kiểm tra phòng còn trống, loại trừ một booking cụ thể (dùng khi đổi ngày booking)
     */
    boolean isRoomAvailableExcludingBooking(Long roomId, LocalDate checkIn, LocalDate checkOut, Long excludeBookingId);

    /**
     * Tìm các phòng còn trống tại hotel trong khoảng ngày
     */
    AvailabilityResponse searchAvailability(Long hotelId, LocalDate checkIn, LocalDate checkOut, Integer numberOfGuests);
}
