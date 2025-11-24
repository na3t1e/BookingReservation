package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.UserDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.model.Role;
import com.example.bookreservation.model.User;
import com.example.bookreservation.repository.UserRepository;
import com.example.bookreservation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDto create(UserDto dto) {
        User user = new User();
        user.setUsername(dto.username());
        user.setPassword("plain-text-password"); // или захэшируете позже
        user.setFullName(dto.fullName());

        // Преобразуем String из DTO в enum Role
        Role role = dto.role() != null
                ? Role.valueOf(dto.role().toUpperCase())
                : Role.MEMBER;

        user.setRole(role);

        return toDto(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User getByIdEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, Math.min(size, 50)))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAdmin(Long userId) {
        return userRepository.findById(userId)
                .map(user -> user.getRole() == Role.ADMIN)
                .orElse(false);
    }

    // Преобразуем enum Role → String для DTO
    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(user.getRole().name()) // ← здесь .name() → String
                .build();
    }
}