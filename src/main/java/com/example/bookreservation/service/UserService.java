package com.example.bookreservation.service;

import com.example.bookreservation.dto.UserDto;
import com.example.bookreservation.model.User;

import java.util.List;

public interface UserService {
    UserDto create(UserDto dto);
    UserDto getById(Long id);
    User getByIdEntity(Long id); // ← нужен для ReservationServiceImpl
    List<UserDto> findAll(int page, int size);
    void delete(Long id);
    boolean isAdmin(Long userId);
}