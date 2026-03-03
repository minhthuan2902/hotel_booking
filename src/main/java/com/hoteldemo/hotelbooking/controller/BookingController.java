package com.hoteldemo.hotelbooking.controller;

import com.hoteldemo.hotelbooking.dto.ApiResponse;
import com.hoteldemo.hotelbooking.dto.request.BookingRequest;
import com.hoteldemo.hotelbooking.dto.request.CancelBookingRequest;
import com.hoteldemo.hotelbooking.dto.response.BookingResponse;
import com.hoteldemo.hotelbooking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * Tạo booking mới (giữ chỗ)
     * POST /api/bookings
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request) {
        BookingResponse booking = bookingService.createBooking(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đặt phòng thành công. Vui lòng thanh toán trong thời gian quy định.", booking));
    }

    /**
     * Xác nhận booking (sau khi thanh toán)
     * POST /api/bookings/{bookingCode}/confirm
     */
    @PostMapping("/{bookingCode}/confirm")
    public ResponseEntity<ApiResponse<BookingResponse>> confirmBooking(
            @PathVariable String bookingCode) {
        BookingResponse booking = bookingService.confirmBooking(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Xác nhận đặt phòng thành công", booking));
    }

    /**
     * Hủy booking
     * POST /api/bookings/{bookingCode}/cancel
     */
    @PostMapping("/{bookingCode}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable String bookingCode,
            @RequestBody(required = false) CancelBookingRequest request) {
        BookingResponse booking = bookingService.cancelBooking(bookingCode, request);
        return ResponseEntity.ok(ApiResponse.success("Hủy đặt phòng thành công", booking));
    }

    /**
     * Lấy thông tin booking theo mã
     * GET /api/bookings/{bookingCode}
     */
    @GetMapping("/{bookingCode}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingByCode(
            @PathVariable String bookingCode) {
        BookingResponse booking = bookingService.getBookingByCode(bookingCode);
        return ResponseEntity.ok(ApiResponse.success(booking));
    }

    /**
     * Lấy danh sách booking của user hiện tại
     * GET /api/bookings/my
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings() {
        List<BookingResponse> bookings = bookingService.getMyBookings();
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }

    /**
     * Lấy danh sách booking theo hotel (admin/staff)
     * GET /api/bookings/hotel/{hotelId}
     */
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getBookingsByHotel(
            @PathVariable Long hotelId) {
        List<BookingResponse> bookings = bookingService.getBookingsByHotel(hotelId);
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }

    /**
     * Check-in (admin/staff)
     * POST /api/bookings/{bookingCode}/check-in
     */
    @PostMapping("/{bookingCode}/check-in")
    public ResponseEntity<ApiResponse<BookingResponse>> checkIn(
            @PathVariable String bookingCode) {
        BookingResponse booking = bookingService.checkIn(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Check-in thành công", booking));
    }

    /**
     * Check-out (admin/staff)
     * POST /api/bookings/{bookingCode}/check-out
     */
    @PostMapping("/{bookingCode}/check-out")
    public ResponseEntity<ApiResponse<BookingResponse>> checkOut(
            @PathVariable String bookingCode) {
        BookingResponse booking = bookingService.checkOut(bookingCode);
        return ResponseEntity.ok(ApiResponse.success("Check-out thành công", booking));
    }
}
