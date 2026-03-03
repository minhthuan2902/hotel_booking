package com.hoteldemo.hotelbooking.repository;

import com.hoteldemo.hotelbooking.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    
    Optional<Hotel> findByHotelCode(String hotelCode);
    
    boolean existsByHotelCode(String hotelCode);
    
    List<Hotel> findByCity(String city);
    
    List<Hotel> findByNameContainingIgnoreCase(String name);
    
    List<Hotel> findByCityContainingIgnoreCase(String city);
    
    List<Hotel> findByRatingGreaterThanEqual(Double rating);

    /**
     * Tìm khách sạn theo thành phố với hỗ trợ tiếng Việt (dùng COLLATE utf8mb4_unicode_ci)
     */
    @Query(value = "SELECT * FROM hotels WHERE city COLLATE utf8mb4_unicode_ci LIKE CONCAT('%', :city, '%')", nativeQuery = true)
    List<Hotel> searchByCityVietnamese(@Param("city") String city);

    /**
     * Tìm khách sạn theo tên với hỗ trợ tiếng Việt
     */
    @Query(value = "SELECT * FROM hotels WHERE name COLLATE utf8mb4_unicode_ci LIKE CONCAT('%', :name, '%')", nativeQuery = true)
    List<Hotel> searchByNameVietnamese(@Param("name") String name);
}
