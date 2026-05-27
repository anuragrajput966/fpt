package com.fpt.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.fpt.entity.Course;
import com.fpt.entity.Semester;
import com.fpt.exception.ResourceNotFoundException;
import com.fpt.payload.SemesterDto;
import com.fpt.repository.CourseRepository;
import com.fpt.repository.SemesterRepository;
import com.fpt.entity.User;
import com.fpt.repository.UserRepository;
import com.fpt.service.SemesterService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

@Service
public class SemesterServiceImpl implements SemesterService {

    private final SemesterRepository semesterRepository;
    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    public SemesterServiceImpl(SemesterRepository semesterRepository, CourseRepository courseRepository, ModelMapper modelMapper, UserRepository userRepository) {
        this.semesterRepository = semesterRepository;
        this.courseRepository = courseRepository;
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
    }

    private String getUserNameById(String createdBy) {
        if (createdBy != null && createdBy.matches("\\d+")) {
            return userRepository.findById(Long.parseLong(createdBy))
                    .map(User::getUserName)
                    .orElse(createdBy);
        }
        return createdBy;
    }

    @Override
    public SemesterDto createSemester(Long courseId, SemesterDto semesterDto) {
        // 1. Retrieve the course, throwing an exception if not found
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Prevent adding a semester if the associated course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Map DTO to entity and set the relationship
        Semester semester = modelMapper.map(semesterDto, Semester.class);
        semester.setCourse(course); // Set the foreign key
        
        // Automatically set createdAt to the current date and time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        semester.setCreatedAt(LocalDateTime.now().format(formatter));

        String createdBy = "System";
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                createdBy = userRepository.findByEmail(email)
                        .map(user -> String.valueOf(user.getUserId()))
                        .orElse(email);
            }
        }
        semester.setCreatedBy(createdBy);

        // 3. Save to database
        Semester savedSemester = semesterRepository.save(semester);

        // 4. Return as DTO
        SemesterDto dto = modelMapper.map(savedSemester, SemesterDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        return dto;
    }

    @Override
    public List<SemesterDto> getSemestersByCourseId(Long courseId) {
        // 1. Verify if the course exists, otherwise throw exception
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Retrieve semesters from repository and map to DTOs
        List<Semester> semesters = semesterRepository.findByCourseCourseId(courseId);
        return semesters.stream()
                .map(semester -> {
                    SemesterDto dto = modelMapper.map(semester, SemesterDto.class);
                    dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public SemesterDto getSemesterById(Long courseId, Long semesterId) {
        // 1. Verify if the course exists
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Check if the course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Retrieve the semester by its ID
        Semester semester = semesterRepository.findById(semesterId).orElseThrow(
                () -> new ResourceNotFoundException("Semester", "id", semesterId)
        );

        // Check if the semester is soft-deleted
        if ("Yes".equalsIgnoreCase(semester.getIsDelete())) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 3. Validate that the retrieved semester actually belongs to the specified course
        if (!semester.getCourse().getCourseId().equals(courseId)) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 4. Map the entity to DTO and return
        SemesterDto dto = modelMapper.map(semester, SemesterDto.class);
        dto.setCreatedBy(getUserNameById(dto.getCreatedBy()));
        return dto;
    }

    @Override
    public SemesterDto updateSemester(Long courseId, Long semesterId, SemesterDto semesterDto) {
        // 1. Verify if the course exists
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Check if the course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Retrieve the semester by its ID
        Semester semester = semesterRepository.findById(semesterId).orElseThrow(
                () -> new ResourceNotFoundException("Semester", "id", semesterId)
        );

        // Check if the semester is soft-deleted
        if ("Yes".equalsIgnoreCase(semester.getIsDelete())) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 3. Validate that the retrieved semester actually belongs to the specified course
        if (!semester.getCourse().getCourseId().equals(courseId)) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 4. Update the allowed fields
        semester.setSemFee(semesterDto.getSemFee());
        semester.setSemName(semesterDto.getSemName());
        semester.setCertificateName(semesterDto.getCertificateName());
        semester.setSemCode(semesterDto.getSemCode());
        semester.setDuration(semesterDto.getDuration());
        semester.setIsActive(semesterDto.getIsActive());

        // 5. Update timestamp and audit fields
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        semester.setUpdatedAt(LocalDateTime.now().format(formatter));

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
        semester.setUpdatedBy(updatedBy);

        // 6. Save changes to DB and return mapped DTO
        Semester updatedSemester = semesterRepository.save(semester);
        SemesterDto updatedDto = modelMapper.map(updatedSemester, SemesterDto.class);
        updatedDto.setCreatedBy(getUserNameById(updatedDto.getCreatedBy()));
        return updatedDto;
    }

    @Override
    public void deleteSemester(Long courseId, Long semesterId) {
        // 1. Verify if the course exists
        Course course = courseRepository.findById(courseId).orElseThrow(
                () -> new ResourceNotFoundException("Course", "id", courseId)
        );

        // Check if the course is soft-deleted
        if ("Yes".equalsIgnoreCase(course.getIsDelete())) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }

        // 2. Retrieve the semester by its ID
        Semester semester = semesterRepository.findById(semesterId).orElseThrow(
                () -> new ResourceNotFoundException("Semester", "id", semesterId)
        );

        // Check if the semester is soft-deleted
        if ("Yes".equalsIgnoreCase(semester.getIsDelete())) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 3. Validate that the retrieved semester actually belongs to the specified course
        if (!semester.getCourse().getCourseId().equals(courseId)) {
            throw new ResourceNotFoundException("Semester", "id", semesterId);
        }

        // 4. Perform soft delete
        semester.setIsDelete("Yes");

        // 5. Update timestamp and audit fields
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        semester.setUpdatedAt(LocalDateTime.now().format(formatter));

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
        semester.setUpdatedBy(updatedBy);

        // 6. Save changes to DB
        semesterRepository.save(semester);
    }
}