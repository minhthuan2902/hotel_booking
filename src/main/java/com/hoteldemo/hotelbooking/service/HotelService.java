package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.request.HotelRequest;
import com.hoteldemo.hotelbooking.dto.response.HotelResponse;

import java.util.List;

public interface HotelService {
    
    HotelResponse createHotel(HotelRequest request);
    
    HotelResponse getHotelById(Long id);
    
    List<HotelResponse> getAllHotels();
    
    List<HotelResponse> searchHotelsByCity(String city);
    
    List<HotelResponse> searchHotelsByName(String name);
    
    HotelResponse updateHotel(Long id, HotelRequest request);
    
    void deleteHotel(Long id);
}
