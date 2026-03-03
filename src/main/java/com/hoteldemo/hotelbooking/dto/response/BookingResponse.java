package com.hoteldemo.hotelbooking.dto.response;

import com.hoteldemo.hotelbooking.enums.BookingStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {

    private Long id;
    private String bookingCode;
    
    // User info
    private Long userId;
    private String username;
    private String userFullName;
    private String userEmail;
    private String userPhone;
    
    // Room info
    private Long roomId;
    private String roomNumber;
    private String roomType;
    
    // Hotel info
    private Long hotelId;
    private String hotelName;
    private String hotelAddress;
    
    // Booking details
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfNights;
    private Integer numberOfGuests;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private String specialRequests;
    
    // Timestamps
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
}
