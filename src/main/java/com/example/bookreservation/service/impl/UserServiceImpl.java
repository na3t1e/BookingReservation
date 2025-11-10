package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.UserDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.mapper.UserMapper;
import com.example.bookreservation.model.User;
import com.example.bookreservation.repository.UserRepository;
import com.example.bookreservation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper mapper;

    @Override
    public UserDto create(UserDto dto) {
        User u = mapper.toEntity(dto);
        u = userRepository.save(u);
        return mapper.toDto(u);
    }

    @Override
    public UserDto getById(Long id) {
        return userRepository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public List<UserDto> findAll(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size))
                .stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }
}
