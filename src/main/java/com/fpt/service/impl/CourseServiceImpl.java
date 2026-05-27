package com.fpt.service.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.fpt.entity.Course;
import com.fpt.exception.ResourceNotFoundException;
import com.fpt.payload.CourseDto;
import com.fpt.repository.CourseRepository;
import com.fpt.entity.User;
import com.fpt.repository.UserRepository;
import com.fpt.service.CourseService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    // Constructor injection for Repositories and ModelMapper
    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper modelMapper, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
    }

    private String getUserNameById(String createdBy) {
        if (createdBy != null && createdBy.matches("\\d+")) { // Check if it's a numeric ID
            return userRepository.findById(Long.parseLong(createdBy))
                    .map(User::getUserName)
                    .orElse(createdBy); // Return original if user is not found
        }
        return createdBy; // Return original if it is null or a text string
    }

    
    @Override
    public CourseDto createCourse(CourseDto courseDto) {
        // 1. Map DTO to Entity using ModelMapper
        Course course = modelMapper.map(courseDto, Course.class);
        
        // Automatically set createdAt to the current date and time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        course.setCreatedAt(LocalDateTime.now().format(formatter));

        // 2. Save Entity to Database
        Course savedCourse = courseRepository.save(course);

        // 3. Map saved Entity back to DTO and return
        CourseDto savedDto = modelMapper.map(savedCourse, CourseDto.class);
        savedDto.setCreatedBy(getUserNameById(savedDto.getCreatedBy()));
        return savedDto;
    }

    @Override
    public CourseDto getCourseById(Long courseId) {
        // 1. Find the course by ID, or throw our custom exception if not found
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Check if the course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Map the found Entity to DTO and return
        CourseDto dto = modelMapper.map(course, CourseDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        return dto;
    }

    @Override
    public List<CourseDto> getAllCourses() {
        List<Course> courses = courseRepository.findAll();
        return courses.stream()
                .filter(course -> "No".equalsIgnoreCase(course.getIsDelete()))
                .map(course -> {
                    CourseDto dto = modelMapper.map(course, CourseDto.class);
                    dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public CourseDto updateCourse(Long courseId, CourseDto courseDto) {
        // 1. Find the course by ID
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Check if the course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Update allowed fields
        course.setCourseFee(courseDto.getCourseFee());
        course.setCourseName(courseDto.getCourseName());
        course.setCourseCode(courseDto.getCourseCode());
        course.setCurriculumLink(courseDto.getCurriculumLink());
        course.setIsActive(courseDto.getIsActive());

        // 3. Update audit fields
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        course.setUpdatedAt(LocalDateTime.now().format(formatter));

        String updatedBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                updatedBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        course.setUpdatedBy(updatedBy);

        // 4. Save to database and return as DTO
        Course updatedCourse = courseRepository.save(course);
        CourseDto updatedDto = modelMapper.map(updatedCourse, CourseDto.class);
        updatedDto.setCreatedBy(getUserNameById(updatedDto.getCreatedBy()));
        return updatedDto;
    }

    @Override
    public void deleteCourse(Long courseId) {
        // 1. Find the course by ID, or throw exception if not found
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // 2. Perform soft delete
        course.setIsDelete("Yes");

        // 3. Update timestamp and audit fields
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        course.setUpdatedAt(LocalDateTime.now().format(formatter));

        String updatedBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                updatedBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        course.setUpdatedBy(updatedBy);

        // 4. Save changes to DB
        courseRepository.save(course);
    }
}
