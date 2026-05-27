package com.fpt.service.impl;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import com.fpt.entity.Role;
import com.fpt.entity.User;
import com.fpt.payload.UserRequestDto;
import com.fpt.payload.UserResponseDto;
import com.fpt.repository.RoleRepository;
import com.fpt.repository.UserRepository;
import com.fpt.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    
    // Injecting the bean you configured
    private final ModelMapper modelMapper;

    private String getUserNameById(String createdBy) {
        if (createdBy != null && createdBy.matches("\\d+")) {
            return userRepository.findById(Long.parseLong(createdBy))
                    .map(User::getUserName)
                    .orElse(createdBy);
        }
        return createdBy;
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        // 1. Map DTO to Entity (Nulls are skipped, preserving defaults)
        User user = modelMapper.map(userRequestDto, User.class);

        // 2. Fetch and assign the Role
        Role role = roleRepository.findById(userRequestDto.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found with ID: " + userRequestDto.getRoleId()));
        user.setRole(role);

        // 3. Set Audit fields manually (if not handled by JPA Auditing)
        user.setCreatedAt(LocalDateTime.now().toString());
        
        // Fetch dynamic user from Security Context
        String currentPrincipalName = "System"; // Fallback
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                currentPrincipalName = ((UserDetails) principal).getUsername();
            }
        }
        user.setCreatedBy(currentPrincipalName); 

        // 4. Save to DB
        User savedUser = userRepository.save(user);

        // 5. Map the saved entity back to a Response DTO for Angular
        UserResponseDto dto = modelMapper.map(savedUser, UserResponseDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        return dto;
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        // Convert the list of Entities into a list of DTOs
        return users.stream()
                .map(user -> {
                    UserResponseDto dto = modelMapper.map(user, UserResponseDto.class);
                    dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
                    return dto;
                })
                .collect(Collectors.toList());
    }
 
    @Override
    public UserResponseDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        UserResponseDto dto = modelMapper.map(user, UserResponseDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        return dto;
    }
}