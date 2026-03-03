package com.hoteldemo.hotelbooking.mapper;

import com.hoteldemo.hotelbooking.dto.request.HotelRequest;
import com.hoteldemo.hotelbooking.dto.response.HotelResponse;
import com.hoteldemo.hotelbooking.entity.Hotel;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface HotelMapper {

    Hotel toEntity(HotelRequest request);

    @Mapping(target = "totalRooms", expression = "java(hotel.getRooms() != null ? hotel.getRooms().size() : 0)")
    HotelResponse toResponse(Hotel hotel);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Hotel hotel, HotelRequest request);
}
