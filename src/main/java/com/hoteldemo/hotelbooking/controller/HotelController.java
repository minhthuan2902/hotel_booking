package com.hoteldemo.hotelbooking.controller;

import com.hoteldemo.hotelbooking.dto.ApiResponse;
import com.hoteldemo.hotelbooking.dto.request.HotelRequest;
import com.hoteldemo.hotelbooking.dto.response.HotelResponse;
import com.hoteldemo.hotelbooking.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<ApiResponse<HotelResponse>> createHotel(@Valid @RequestBody HotelRequest request) {
        HotelResponse createdHotel = hotelService.createHotel(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo khách sạn thành công", createdHotel));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<HotelResponse>>> getAllHotels() {
        List<HotelResponse> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(ApiResponse.success(hotels));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HotelResponse>> getHotelById(@PathVariable Long id) {
        HotelResponse hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(ApiResponse.success(hotel));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<HotelResponse>>> searchHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String name) {
        List<HotelResponse> hotels;
        if (city != null && !city.isEmpty()) {
            hotels = hotelService.searchHotelsByCity(city);
        } else if (name != null && !name.isEmpty()) {
            hotels = hotelService.searchHotelsByName(name);
        } else {
            hotels = hotelService.getAllHotels();
        }
        return ResponseEntity.ok(ApiResponse.success(hotels));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<HotelResponse>> updateHotel(
            @PathVariable Long id,
            @Valid @RequestBody HotelRequest request) {
        HotelResponse updatedHotel = hotelService.updateHotel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật khách sạn thành công", updatedHotel));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa khách sạn thành công", null));
    }
}
