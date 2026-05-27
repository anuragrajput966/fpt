package com.fpt.service;

import java.util.List;

import com.fpt.payload.UserRequestDto;
import com.fpt.payload.UserResponseDto;

public interface UserService {
    
    UserResponseDto createUser(UserRequestDto userRequestDto);
    List<UserResponseDto> getAllUsers();
    UserResponseDto getUserById(Long userId);
}