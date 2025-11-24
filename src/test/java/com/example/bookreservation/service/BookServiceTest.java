/*
package com.example.bookreservation.service;

import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.mapper.BookMapper;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.repository.BookRepository;
import com.example.bookreservation.service.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private final BookRepository repo = Mockito.mock(BookRepository.class);
    private final BookMapper mapper = Mappers.getMapper(BookMapper.class);
    private final BookServiceImpl service = new BookServiceImpl(repo, mapper);

    @Test
    void createAndGet() {
        Book b = Book.builder().id(1L).title("Clean Code").author("Robert C. Martin").availableCopies(2).build();
        when(repo.save(any())).thenReturn(b);
        BookDto dto = BookDto.builder().title("Clean Code").author("Robert C. Martin").availableCopies(2).build();
        BookDto res = service.create(dto);
        assertThat(res.getId()).isEqualTo(1L);
        verify(repo, times(1)).save(any());
    }

    @Test
    void findAllPage() {
        Book b = Book.builder().id(1L).title("Clean Code").author("Robert C. Martin").availableCopies(1).build();
        Page<Book> page = new PageImpl<>(List.of(b));
        when(repo.findByTitleContainingIgnoreCase(anyString(), any(Pageable.class))).thenReturn(page);
        Page<BookDto> res = service.findAll("Clean Code", 0, 20);
        assertThat(res.getContent()).hasSize(1);
        verify(repo, times(1)).findByTitleContainingIgnoreCase(anyString(), any(Pageable.class));
    }
}
*/
