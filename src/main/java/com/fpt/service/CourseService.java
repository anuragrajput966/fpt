package com.fpt.service;

import com.fpt.payload.CourseDto;

import java.util.List;

public interface CourseService {

    CourseDto createCourse(CourseDto courseDto);

    CourseDto getCourseById(Long courseId);

    List<CourseDto> getAllCourses();

    void deleteCourse(Long courseId);

    CourseDto updateCourse(Long courseId, CourseDto courseDto);
}
