package com.example.bookreservation.mapper;

import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReservationMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "book.id", target = "bookId")
    @Mapping(source = "status", target = "status")
    ReservationDto toDto(Reservation r);
}
