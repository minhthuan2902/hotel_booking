package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.request.BookingRequest;
import com.hoteldemo.hotelbooking.dto.request.CancelBookingRequest;
import com.hoteldemo.hotelbooking.dto.response.BookingResponse;
import com.hoteldemo.hotelbooking.entity.Booking;
import com.hoteldemo.hotelbooking.entity.Room;
import com.hoteldemo.hotelbooking.entity.User;
import com.hoteldemo.hotelbooking.enums.BookingStatus;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.exception.ResourceNotFoundException;
import com.hoteldemo.hotelbooking.repository.BookingRepository;
import com.hoteldemo.hotelbooking.repository.RoomRepository;
import com.hoteldemo.hotelbooking.service.BookingService;
import com.hoteldemo.hotelbooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final InventoryService inventoryService;

    @Value("${booking.hold.expiration.minutes:15}")
    private int holdExpirationMinutes;

    @Override
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking for room {} from {} to {}", 
                request.getRoomId(), request.getCheckInDate(), request.getCheckOutDate());
        
        // Validate dates
        validateBookingDates(request.getCheckInDate(), request.getCheckOutDate());
        
        // Get current user
        User currentUser = getCurrentUser();
        
        // Get room
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.ROOM_NOT_FOUND));
        
        // Check capacity
        if (request.getNumberOfGuests() > room.getCapacity()) {
            throw new BusinessException(ErrorCode.ROOM_INVALID_CAPACITY, 
                    "Phòng chỉ chứa tối đa " + room.getCapacity() + " khách");
        }
        
        // Kiểm tra phòng còn trống (Booking-centric: check overlap với booking hiện có)
        if (!inventoryService.isRoomAvailable(request.getRoomId(), request.getCheckInDate(), request.getCheckOutDate())) {
            throw new BusinessException(ErrorCode.ROOM_NOT_AVAILABLE, 
                    "Phòng không còn trống trong khoảng thời gian này");
        }
        
        // Calculate total amount
        long numberOfNights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal totalAmount = room.getPrice().multiply(BigDecimal.valueOf(numberOfNights));
        
        // Generate booking code
        String bookingCode = generateBookingCode();
        
        // Create booking
        Booking booking = Booking.builder()
                .bookingCode(bookingCode)
                .user(currentUser)
                .room(room)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .numberOfNights((int) numberOfNights)
                .numberOfGuests(request.getNumberOfGuests())
                .totalAmount(totalAmount)
                .status(BookingStatus.PENDING_PAYMENT)
                .specialRequests(request.getSpecialRequests())
                .expiresAt(LocalDateTime.now().plusMinutes(holdExpirationMinutes))
                .build();
        
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Created booking {} with status PENDING_PAYMENT", bookingCode);
        
        return mapToBookingResponse(savedBooking);
    }

    @Override
    public BookingResponse confirmBooking(String bookingCode) {
        log.info("Confirming booking {}", bookingCode);
        
        Booking booking = getBookingEntityByCode(bookingCode);
        
        // Kiểm tra trạng thái
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                    "Không thể xác nhận booking với trạng thái " + booking.getStatus());
        }
        
        // Kiểm tra hết hạn chưa
        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                    "Booking đã hết hạn giữ chỗ. Vui lòng đặt lại.");
        }
        
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setExpiresAt(null); // Xóa expiration khi đã confirm
        
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking {} confirmed successfully", bookingCode);
        
        return mapToBookingResponse(savedBooking);
    }

    @Override
    public BookingResponse cancelBooking(String bookingCode, CancelBookingRequest request) {
        log.info("Cancelling booking {}", bookingCode);
        
        Booking booking = getBookingEntityByCode(bookingCode);
        
        // Kiểm tra quyền: chỉ user đặt hoặc admin mới có thể hủy
        User currentUser = getCurrentUser();
        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Bạn không có quyền hủy booking này");
        }
        
        // Kiểm tra trạng thái có thể hủy
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.BOOKING_ALREADY_CANCELLED);
        }
        if (booking.getStatus() == BookingStatus.CHECKED_IN || 
            booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new BusinessException(ErrorCode.BOOKING_CANNOT_CANCEL, 
                    "Không thể hủy booking đã check-in hoặc check-out");
        }
        
        // Update booking
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        if (request != null && request.getCancellationReason() != null) {
            booking.setCancellationReason(request.getCancellationReason());
        }
        
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking {} cancelled successfully", bookingCode);
        
        return mapToBookingResponse(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingByCode(String bookingCode) {
        Booking booking = getBookingEntityByCode(bookingCode);
        return mapToBookingResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.BOOKING_NOT_FOUND));
        return mapToBookingResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings() {
        User currentUser = getCurrentUser();
        List<Booking> bookings = bookingRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());
        return bookings.stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByHotel(Long hotelId) {
        List<Booking> bookings = bookingRepository.findByHotelId(hotelId);
        return bookings.stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Scheduled(fixedRate = 60000) // Chạy mỗi phút
    public void processExpiredBookings() {
        log.debug("Processing expired bookings...");
        
        List<Booking> expiredBookings = bookingRepository.findExpiredBookings(
                BookingStatus.PENDING_PAYMENT, LocalDateTime.now());
        
        for (Booking booking : expiredBookings) {
            try {
                log.info("Processing expired booking {}", booking.getBookingCode());
                
                // Update status to EXPIRED (không cần release inventory vì dùng Booking-centric)
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);
                
                log.info("Booking {} marked as EXPIRED", booking.getBookingCode());
            } catch (Exception e) {
                log.error("Error processing expired booking {}: {}", 
                        booking.getBookingCode(), e.getMessage());
            }
        }
        
        if (!expiredBookings.isEmpty()) {
            log.info("Processed {} expired bookings", expiredBookings.size());
        }
    }

    @Override
    public BookingResponse checkIn(String bookingCode) {
        log.info("Processing check-in for booking {}", bookingCode);
        
        Booking booking = getBookingEntityByCode(bookingCode);
        
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                    "Chỉ có thể check-in booking đã xác nhận");
        }
        
        // Kiểm tra ngày check-in
        if (booking.getCheckInDate().isAfter(LocalDate.now())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                    "Chưa đến ngày check-in");
        }
        
        booking.setStatus(BookingStatus.CHECKED_IN);
        Booking savedBooking = bookingRepository.save(booking);
        
        log.info("Booking {} checked-in successfully", bookingCode);
        return mapToBookingResponse(savedBooking);
    }

    @Override
    public BookingResponse checkOut(String bookingCode) {
        log.info("Processing check-out for booking {}", bookingCode);
        
        Booking booking = getBookingEntityByCode(bookingCode);
        
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, 
                    "Chỉ có thể check-out booking đã check-in");
        }
        
        booking.setStatus(BookingStatus.CHECKED_OUT);
        Booking savedBooking = bookingRepository.save(booking);
        
        log.info("Booking {} checked-out successfully", bookingCode);
        return mapToBookingResponse(savedBooking);
    }

    // ============= Private helper methods =============
    
    private Booking getBookingEntityByCode(String bookingCode) {
        return bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.BOOKING_NOT_FOUND));
    }

    private void validateBookingDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-in và check-out không được để trống");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-out phải sau ngày check-in");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BusinessException(ErrorCode.BOOKING_DATE_INVALID, 
                    "Ngày check-in không được trong quá khứ");
        }
    }

    private String generateBookingCode() {
        String code;
        do {
            // Format: BK + 8 ký tự random (ví dụ: BK-A1B2C3D4)
            code = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (bookingRepository.existsByBookingCode(code));
        return code;
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof User) {
            return (User) principal;
        }
        
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        Room room = booking.getRoom();
        User user = booking.getUser();
        
        return BookingResponse.builder()
                .id(booking.getId())
                .bookingCode(booking.getBookingCode())
                .userId(user.getId())
                .username(user.getUsername())
                .userFullName(user.getFullName())
                .userEmail(user.getEmail())
                .userPhone(user.getPhone())
                .roomId(room.getId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType().name())
                .hotelId(room.getHotel().getId())
                .hotelName(room.getHotel().getName())
                .hotelAddress(room.getHotel().getAddress())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .numberOfNights(booking.getNumberOfNights())
                .numberOfGuests(booking.getNumberOfGuests())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .specialRequests(booking.getSpecialRequests())
                .expiresAt(booking.getExpiresAt())
                .createdAt(booking.getCreatedAt())
                .cancelledAt(booking.getCancelledAt())
                .cancellationReason(booking.getCancellationReason())
                .build();
    }
}
