package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.request.HotelRequest;
import com.hoteldemo.hotelbooking.dto.response.HotelResponse;
import com.hoteldemo.hotelbooking.entity.Hotel;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.exception.ResourceNotFoundException;
import com.hoteldemo.hotelbooking.mapper.HotelMapper;
import com.hoteldemo.hotelbooking.repository.HotelRepository;
import com.hoteldemo.hotelbooking.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    @Override
    public HotelResponse createHotel(HotelRequest request) {
        // Check duplicate hotel code
        if (hotelRepository.existsByHotelCode(request.getHotelCode())) {
            throw new BusinessException(ErrorCode.HOTEL_CODE_EXISTS);
        }
        
        Hotel hotel = hotelMapper.toEntity(request);
        Hotel savedHotel = hotelRepository.save(hotel);
        return hotelMapper.toResponse(savedHotel);
    }

    @Override
    @Transactional(readOnly = true)
    public HotelResponse getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND));
        return hotelMapper.toResponse(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> getAllHotels() {
        return hotelRepository.findAll()
                .stream()
                .map(hotelMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> searchHotelsByCity(String city) {
        return hotelRepository.searchByCityVietnamese(city)
                .stream()
                .map(hotelMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> searchHotelsByName(String name) {
        return hotelRepository.searchByNameVietnamese(name)
                .stream()
                .map(hotelMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public HotelResponse updateHotel(Long id, HotelRequest request) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND));
        
        hotelMapper.updateEntity(hotel, request);
        
        Hotel updatedHotel = hotelRepository.save(hotel);
        return hotelMapper.toResponse(updatedHotel);
    }

    @Override
    public void deleteHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.HOTEL_NOT_FOUND));
        hotelRepository.delete(hotel);
    }
}
