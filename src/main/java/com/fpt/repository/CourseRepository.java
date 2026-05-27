package com.fpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fpt.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

}
