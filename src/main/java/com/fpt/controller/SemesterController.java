package com.fpt.controller;

import com.fpt.payload.SemesterDto;
import com.fpt.service.SemesterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Semester Management", description = "APIs for managing semesters")
@CrossOrigin(origins = "http://localhost:4200")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    // POST mapping to create a semester tied to a course
    // http://localhost:8080/api/v1/courses/1/semesters
    @Operation(summary = "Create a new semester", description = "Adds a new semester to a specific course via course ID")
    @PostMapping("/courses/{courseId}/semesters")
    public ResponseEntity<SemesterDto> createSemester(
            @PathVariable(value = "courseId") Long courseId,
            @Valid @RequestBody SemesterDto semesterDto) {
        SemesterDto savedSemester = semesterService.createSemester(courseId, semesterDto);
        return new ResponseEntity<>(savedSemester, HttpStatus.CREATED);
    }

    // GET mapping to fetch all semesters for a specific course
    // http://localhost:8080/api/v1/courses/1/semesters
    @Operation(summary = "Get semesters by course ID", description = "Fetches all semesters associated with a specific course")
    @GetMapping("/courses/{courseId}/semesters")
    public ResponseEntity<List<SemesterDto>> getSemestersByCourseId(@PathVariable(value = "courseId") Long courseId) {
        List<SemesterDto> semesters = semesterService.getSemestersByCourseId(courseId);
        return ResponseEntity.ok(semesters);
    }

    // GET mapping to fetch a specific semester by its ID
    // http://localhost:8080/api/v1/courses/1/semesters/1
    @Operation(summary = "Get a semester by ID", description = "Fetches a specific semester by its ID for a given course")
    @GetMapping("/courses/{courseId}/semesters/{semesterId}")
    public ResponseEntity<SemesterDto> getSemesterById(
            @PathVariable(value = "courseId") Long courseId,
            @PathVariable(value = "semesterId") Long semesterId) {
        SemesterDto semesterDto = semesterService.getSemesterById(courseId, semesterId);
        return ResponseEntity.ok(semesterDto);
    }

    // PUT mapping to update a specific semester
    // http://localhost:8080/api/v1/courses/1/semesters/1
    @Operation(summary = "Update a semester", description = "Updates semester details like fee, name, certificate name, code, duration, and active status")
    @PutMapping("/courses/{courseId}/semesters/{semesterId}")
    public ResponseEntity<SemesterDto> updateSemester(
            @PathVariable(value = "courseId") Long courseId,
            @PathVariable(value = "semesterId") Long semesterId,
            @Valid @RequestBody SemesterDto semesterDto) {
        SemesterDto updatedSemester = semesterService.updateSemester(courseId, semesterId, semesterDto);
        return ResponseEntity.ok(updatedSemester);
    }

    // DELETE mapping to remove a specific semester by its ID
    // http://localhost:8080/api/v1/courses/1/semesters/1
    @Operation(summary = "Delete a semester", description = "Deletes a specific semester by its ID for a given course")
    @DeleteMapping("/courses/{courseId}/semesters/{semesterId}")
    public ResponseEntity<String> deleteSemester(
            @PathVariable(value = "courseId") Long courseId,
            @PathVariable(value = "semesterId") Long semesterId) {
        semesterService.deleteSemester(courseId, semesterId);
        return new ResponseEntity<>("Semester deleted successfully", HttpStatus.OK);
    }
}