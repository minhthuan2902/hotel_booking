package com.hoteldemo.hotelbooking.controller;

import com.hoteldemo.hotelbooking.dto.ApiResponse;
import com.hoteldemo.hotelbooking.dto.response.AvailabilityResponse;
import com.hoteldemo.hotelbooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AvailabilityController {

    private final InventoryService inventoryService;

    /**
     * Tìm phòng còn trống tại hotel trong khoảng ngày
     * GET /api/availability?hotelId=1&checkIn=2026-03-01&checkOut=2026-03-03&guests=2
     */
    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<AvailabilityResponse>> searchAvailability(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(required = false) Integer guests) {
        
        AvailabilityResponse availability = inventoryService.searchAvailability(
                hotelId, checkIn, checkOut, guests);
        return ResponseEntity.ok(ApiResponse.success(availability));
    }

    /**
     * Kiểm tra phòng cụ thể còn trống không
     * GET /api/availability/check?roomId=1&checkIn=2026-03-01&checkOut=2026-03-03
     */
    @GetMapping("/availability/check")
    public ResponseEntity<ApiResponse<Boolean>> checkRoomAvailability(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        
        boolean available = inventoryService.isRoomAvailable(roomId, checkIn, checkOut);
        String message = available ? "Phòng còn trống" : "Phòng đã hết";
        return ResponseEntity.ok(ApiResponse.success(message, available));
    }
}
