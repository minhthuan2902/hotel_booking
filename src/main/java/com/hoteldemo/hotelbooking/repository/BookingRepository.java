package com.hoteldemo.hotelbooking.repository;

import com.hoteldemo.hotelbooking.entity.Booking;
import com.hoteldemo.hotelbooking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    boolean existsByBookingCode(String bookingCode);

    List<Booking> findByUserId(Long userId);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByRoomId(Long roomId);

    List<Booking> findByStatus(BookingStatus status);

    /**
     * Tìm booking hết hạn cần xử lý (PENDING_PAYMENT và đã quá expiresAt)
     */
    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.expiresAt < :now")
    List<Booking> findExpiredBookings(@Param("status") BookingStatus status, 
                                       @Param("now") LocalDateTime now);

    /**
     * Kiểm tra phòng có booking trong khoảng ngày không (không tính CANCELLED, EXPIRED)
     */
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status NOT IN ('CANCELLED', 'EXPIRED') " +
           "AND b.checkInDate < :checkOut AND b.checkOutDate > :checkIn")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
                                          @Param("checkIn") LocalDate checkIn,
                                          @Param("checkOut") LocalDate checkOut);

    /**
     * Lấy tất cả booking của user theo trạng thái
     */
    List<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, BookingStatus status);

    /**
     * Lấy booking theo hotel
     */
    @Query("SELECT b FROM Booking b WHERE b.room.hotel.id = :hotelId ORDER BY b.createdAt DESC")
    List<Booking> findByHotelId(@Param("hotelId") Long hotelId);
}
