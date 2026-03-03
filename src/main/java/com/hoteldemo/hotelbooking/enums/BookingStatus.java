package com.hoteldemo.hotelbooking.enums;

public enum BookingStatus {
    /**
     * Đang chờ thanh toán (giữ chỗ tạm thời)
     */
    PENDING_PAYMENT,
    
    /**
     * Đã xác nhận (đã thanh toán)
     */
    CONFIRMED,
    
    /**
     * Đã hết hạn (quá thời gian giữ chỗ mà chưa thanh toán)
     */
    EXPIRED,
    
    /**
     * Đã hủy
     */
    CANCELLED,
    
    /**
     * Đã check-in
     */
    CHECKED_IN,
    
    /**
     * Đã check-out
     */
    CHECKED_OUT
}
