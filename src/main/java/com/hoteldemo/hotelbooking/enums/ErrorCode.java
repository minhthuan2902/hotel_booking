package com.hoteldemo.hotelbooking.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {
    // Common errors (1xxx)
    SUCCESS(1000, "Thành công"),
    UNKNOWN_ERROR(1001, "Đã xảy ra lỗi không xác định"),
    INVALID_REQUEST(1002, "Yêu cầu không hợp lệ"),
    VALIDATION_ERROR(1003, "Dữ liệu không hợp lệ"),
    UNAUTHORIZED(1004, "Chưa đăng nhập"),
    FORBIDDEN(1005, "Không có quyền truy cập"),
    CONCURRENT_UPDATE(1006, "Dữ liệu đã bị thay đổi bởi người khác"),
    
    // Hotel errors (2xxx)
    HOTEL_NOT_FOUND(2001, "Không tìm thấy khách sạn"),
    HOTEL_ALREADY_EXISTS(2002, "Khách sạn đã tồn tại"),
    HOTEL_CODE_EXISTS(2003, "Mã khách sạn đã tồn tại"),
    HOTEL_NAME_REQUIRED(2004, "Tên khách sạn không được để trống"),
    HOTEL_ADDRESS_REQUIRED(2005, "Địa chỉ khách sạn không được để trống"),
    HOTEL_HAS_ROOMS(2006, "Không thể xóa khách sạn vì còn phòng"),
    
    // Room errors (3xxx)
    ROOM_NOT_FOUND(3001, "Không tìm thấy phòng"),
    ROOM_ALREADY_EXISTS(3002, "Số phòng đã tồn tại trong khách sạn này"),
    ROOM_CODE_EXISTS(3003, "Mã phòng đã tồn tại"),
    ROOM_NOT_AVAILABLE(3004, "Phòng không còn trống"),
    ROOM_INVALID_PRICE(3005, "Giá phòng không hợp lệ"),
    ROOM_INVALID_CAPACITY(3006, "Sức chứa phòng không hợp lệ"),
    
    // Booking errors (4xxx)
    BOOKING_NOT_FOUND(4001, "Không tìm thấy đặt phòng"),
    BOOKING_DATE_INVALID(4002, "Ngày đặt phòng không hợp lệ"),
    BOOKING_ALREADY_CANCELLED(4003, "Đặt phòng đã bị hủy"),
    BOOKING_CANNOT_CANCEL(4004, "Không thể hủy đặt phòng"),
    BOOKING_EXPIRED(4005, "Đặt phòng đã hết hạn giữ chỗ"),
    BOOKING_ALREADY_CONFIRMED(4006, "Đặt phòng đã được xác nhận"),
    
    // Inventory errors (6xxx)
    INVENTORY_NOT_FOUND(6001, "Không tìm thấy thông tin tồn kho"),
    INVENTORY_NOT_AVAILABLE(6002, "Không còn phòng trống"),
    
    // User errors (5xxx)
    USER_NOT_FOUND(5001, "Không tìm thấy người dùng"),
    USER_ALREADY_EXISTS(5002, "Tên đăng nhập đã tồn tại"),
    USER_EMAIL_EXISTS(5003, "Email đã được sử dụng"),
    USER_INVALID_PASSWORD(5004, "Mật khẩu không đúng");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
