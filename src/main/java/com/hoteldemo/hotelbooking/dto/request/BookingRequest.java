package com.hoteldemo.hotelbooking.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequest {

    @NotNull(message = "Room ID không được để trống")
    private Long roomId;

    @NotNull(message = "Ngày check-in không được để trống")
    @FutureOrPresent(message = "Ngày check-in phải từ hôm nay trở đi")
    private LocalDate checkInDate;

    @NotNull(message = "Ngày check-out không được để trống")
    @Future(message = "Ngày check-out phải sau ngày hiện tại")
    private LocalDate checkOutDate;

    @NotNull(message = "Số khách không được để trống")
    @Min(value = 1, message = "Số khách tối thiểu là 1")
    @Max(value = 10, message = "Số khách tối đa là 10")
    private Integer numberOfGuests;

    @Size(max = 500, message = "Yêu cầu đặc biệt không quá 500 ký tự")
    private String specialRequests;
}
