package com.fpt.payload;

import lombok.Data;

@Data
public class UserResponseDto {
    private Long userId;
    private String userName;
    private String email;
    private String contact;
    private String department;
    private String designation;
    
    // ModelMapper will automatically nest the RoleDto inside the UserResponseDto
    private RoleDto role; 

     private String createdAt;
    private String createdBy; // Add this line
    private String updatedAt;
    private String updatedBy; // You might want to add this too if you plan on fetching it later
}