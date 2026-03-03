package com.hoteldemo.hotelbooking.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelRequest {

    @NotBlank(message = "Mã khách sạn không được để trống")
    private String hotelCode;

    @NotBlank(message = "Tên khách sạn không được để trống")
    private String name;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    @NotBlank(message = "Thành phố không được để trống")
    private String city;

    private String description;

    @NotNull(message = "Đánh giá không được để trống")
    @Min(value = 1, message = "Đánh giá tối thiểu là 1")
    @Max(value = 5, message = "Đánh giá tối đa là 5")
    private Double rating;

    private String phoneNumber;

    @Email(message = "Email không hợp lệ")
    private String email;
}
