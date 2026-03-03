package com.hoteldemo.hotelbooking.mapper;

import com.hoteldemo.hotelbooking.dto.request.RoomRequest;
import com.hoteldemo.hotelbooking.dto.response.RoomResponse;
import com.hoteldemo.hotelbooking.entity.Hotel;
import com.hoteldemo.hotelbooking.entity.Room;
import com.hoteldemo.hotelbooking.enums.RoomStatus;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, imports = {RoomStatus.class})
public interface RoomMapper {

    @Mapping(target = "hotel", source = "hotel")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", expression = "java(request.getStatus() != null ? request.getStatus() : RoomStatus.AVAILABLE)")
    Room toEntity(RoomRequest request, Hotel hotel);

    @Mapping(target = "hotelId", source = "hotel.id")
    @Mapping(target = "hotelName", source = "hotel.name")
    RoomResponse toResponse(Room room);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Room room, RoomRequest request);
}
