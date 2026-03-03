package com.hoteldemo.hotelbooking.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelResponse {

    private Long id;
    private String hotelCode;
    private String name;
    private String address;
    private String city;
    private String description;
    private Double rating;
    private String phoneNumber;
    private String email;
    private Integer totalRooms;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
