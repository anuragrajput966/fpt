package com.fpt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "manage_course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(name = "course_fee")
    private Double courseFee;

    @Column(name = "course_name", length = 255)
    private String courseName;

    @Column(name = "course_code", length = 100)
    private String courseCode;

    @Column(name = "curriculum_link", length = 255)
    private String curriculumLink;

    @Column(name = "is_active")
    private String isActive = "Yes";

    @Column(name = "is_delete")
    private String isDelete = "No";

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_at")
    private String updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;
}