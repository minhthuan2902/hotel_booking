package com.hoteldemo.hotelbooking.dto.request;

import com.hoteldemo.hotelbooking.enums.RoomStatus;
import com.hoteldemo.hotelbooking.enums.RoomType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomRequest {

    @NotBlank(message = "Mã phòng không được để trống")
    private String roomCode;

    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @NotNull(message = "Loại phòng không được để trống")
    private RoomType roomType;

    @NotNull(message = "Giá phòng không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phòng phải lớn hơn 0")
    private BigDecimal price;

    @NotNull(message = "Sức chứa không được để trống")
    @Min(value = 1, message = "Sức chứa tối thiểu là 1")
    private Integer capacity;

    private RoomStatus status;

    private String description;

    private String amenities;

    @NotNull(message = "Hotel ID không được để trống")
    private Long hotelId;
}
