package com.fpt.payload;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseDto {

    private Long courseId;
    
    @NotNull(message = "Course fee is mandatory")
    @Min(value = 0, message = "Course fee cannot be negative")
    private Double courseFee;

    @NotBlank(message = "Course name is mandatory")
    private String courseName;

    @NotBlank(message = "Course code is mandatory")
    private String courseCode;
    private String curriculumLink;
    private String isActive;
    private String isDelete;
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;
}