package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.request.BookingRequest;
import com.hoteldemo.hotelbooking.dto.request.CancelBookingRequest;
import com.hoteldemo.hotelbooking.dto.response.BookingResponse;

import java.util.List;

public interface BookingService {

    /**
     * Tạo booking mới (hold/giữ chỗ)
     * Booking sẽ ở trạng thái PENDING_PAYMENT với thời gian hết hạn
     */
    BookingResponse createBooking(BookingRequest request);

    /**
     * Xác nhận booking (sau khi thanh toán thành công)
     */
    BookingResponse confirmBooking(String bookingCode);

    /**
     * Hủy booking
     */
    BookingResponse cancelBooking(String bookingCode, CancelBookingRequest request);

    /**
     * Lấy thông tin booking theo mã
     */
    BookingResponse getBookingByCode(String bookingCode);

    /**
     * Lấy booking theo ID
     */
    BookingResponse getBookingById(Long id);

    /**
     * Lấy danh sách booking của user hiện tại
     */
    List<BookingResponse> getMyBookings();

    /**
     * Lấy danh sách booking theo hotel (cho admin/staff)
     */
    List<BookingResponse> getBookingsByHotel(Long hotelId);

    /**
     * Xử lý các booking hết hạn (scheduled task)
     */
    void processExpiredBookings();

    /**
     * Check-in
     */
    BookingResponse checkIn(String bookingCode);

    /**
     * Check-out
     */
    BookingResponse checkOut(String bookingCode);
}
