package com.example.bookreservation.mapper;

import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.model.Book;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {
    BookDto toDto(Book book);
    Book toEntity(BookDto dto);
}
