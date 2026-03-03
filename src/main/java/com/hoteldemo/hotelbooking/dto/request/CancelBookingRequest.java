package com.hoteldemo.hotelbooking.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CancelBookingRequest {

    @Size(max = 500, message = "Lý do hủy không quá 500 ký tự")
    private String cancellationReason;
}
