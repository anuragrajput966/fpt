package com.fpt.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fpt.entity.Semester;
import java.util.List;

public interface SemesterRepository extends JpaRepository<Semester, Long> {

    // Custom query method to find all semesters associated with a specific course ID
    List<Semester> findByCourseCourseId(Long courseId);
}