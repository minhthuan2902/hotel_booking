package com.hoteldemo.hotelbooking.dto.response;

import com.hoteldemo.hotelbooking.enums.RoomStatus;
import com.hoteldemo.hotelbooking.enums.RoomType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomResponse {

    private Long id;
    private String roomCode;
    private String roomNumber;
    private RoomType roomType;
    private BigDecimal price;
    private Integer capacity;
    private RoomStatus status;
    private String description;
    private String amenities;
    private Long hotelId;
    private String hotelName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
