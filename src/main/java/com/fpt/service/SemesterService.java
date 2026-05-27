package com.fpt.service;

import com.fpt.payload.SemesterDto;

import java.util.List;

public interface SemesterService {

    SemesterDto createSemester(Long courseId, SemesterDto semesterDto);

    List<SemesterDto> getSemestersByCourseId(Long courseId);

    SemesterDto getSemesterById(Long courseId, Long semesterId);

    void deleteSemester(Long courseId, Long semesterId);

    SemesterDto updateSemester(Long courseId, Long semesterId, SemesterDto semesterDto);
}