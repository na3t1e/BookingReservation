package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.mapper.BookMapper;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.repository.BookRepository;
import com.example.bookreservation.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final BookMapper mapper;

    @Override
    public BookDto create(BookDto dto) {
        Book b = mapper.toEntity(dto);
        b = bookRepository.save(b);
        return mapper.toDto(b);
    }

    @Override
    public BookDto getById(Long id) {
        return bookRepository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("Book not found"));
    }

    @Override
    public Page<BookDto> findAll(String title, int page, int size) {
        Page<Book> p = bookRepository.findByTitleContainingIgnoreCase(title == null ? "" : title, PageRequest.of(page, size));
        return p.map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    @Override
    public Slice<BookDto> findSlice(String title, Pageable pageable) {
        String search = title == null ? "" : title;
        Slice<Book> slice = bookRepository.findSliceByTitleContainingIgnoreCase(search, pageable);
        return slice.map(mapper::toDto);
    }
    @Override
    @Transactional
    public BookDto update(Long id, BookDto dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found"));
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setAvailableCopies(dto.getAvailableCopies());
        book = bookRepository.save(book);
        return mapper.toDto(book);
    }
}
