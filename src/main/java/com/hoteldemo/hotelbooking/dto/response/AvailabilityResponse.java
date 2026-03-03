package com.hoteldemo.hotelbooking.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityResponse {

    private Long hotelId;
    private String hotelName;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;
    
    private List<RoomAvailability> availableRooms;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoomAvailability {
        private Long roomId;
        private String roomNumber;
        private String roomCode;
        private String roomType;
        private Integer capacity;
        private BigDecimal pricePerNight;
        private BigDecimal totalPrice;
        private String description;
        private String amenities;
    }
}
