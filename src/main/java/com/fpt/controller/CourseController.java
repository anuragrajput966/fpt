package com.fpt.controller;

import com.fpt.payload.CourseDto;
import com.fpt.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Course Management", description = "APIs for managing courses")
@CrossOrigin(origins = "http://localhost:4200") // Allow Angular to connect
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // POST mapping to handle creating a new course
    //http://localhost:8080/api/v1/courses/users/1
    @Operation(summary = "Create a new course", description = "Adds a new course to the database")
    @PostMapping("/users/{userId}")
    public ResponseEntity<CourseDto> createCourse(
            @PathVariable(value = "userId") Long userId,
            @Valid @RequestBody CourseDto courseDto) {
        
        courseDto.setCreatedBy(String.valueOf(userId));
        CourseDto savedCourse = courseService.createCourse(courseDto);
        return new ResponseEntity<>(savedCourse, HttpStatus.CREATED); // Returns 201 Created
    }

    // New GET mapping to fetch a course by its ID
    //http://localhost:8080/api/v1/courses/1
    @Operation(summary = "Get a course by ID", description = "Fetches a specific course based on its ID")
    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourseById(@PathVariable(name = "id") Long courseId) {
        CourseDto courseDto = courseService.getCourseById(courseId);
        return ResponseEntity.ok(courseDto); // Returns 200 OK with the course data
    }

    // GET mapping to fetch all courses
    //http://localhost:8080/api/v1/courses
    @Operation(summary = "Get all courses", description = "Fetches a list of all available courses")
    @GetMapping
    public ResponseEntity<List<CourseDto>> getAllCourses() {
        List<CourseDto> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses); 
    }

    // PUT mapping to handle updating an existing course
    //http://localhost:8080/api/v1/courses/1
    @Operation(summary = "Update a course", description = "Updates course details like fee, name, code, curriculum link, and active status")
    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> updateCourse(
            @PathVariable(name = "id") Long courseId,
            @Valid @RequestBody CourseDto courseDto) {
        CourseDto updatedCourse = courseService.updateCourse(courseId, courseDto);
        return ResponseEntity.ok(updatedCourse);
    }

    // DELETE mapping to perform a soft delete on a course by ID
    //http://localhost:8080/api/v1/courses/1
    @Operation(summary = "Delete a course", description = "Soft deletes a course by marking is_delete as 'Yes'")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable(name = "id") Long courseId) {
        courseService.deleteCourse(courseId);
        return new ResponseEntity<>("Course deleted successfully", HttpStatus.OK);
    }
}