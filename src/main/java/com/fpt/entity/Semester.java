package com.fpt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "manage_semester")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sem_id")
    private Long semId;

    @Column(name = "sem_fee")
    private Double semFee;

    @Column(name = "sem_name", length = 255)
    private String semName;

    @Column(name = "certificate_name", length = 255)
    private String certificateName;

    @Column(name = "sem_code", length = 100)
    private String semCode;

    @Column(name = "duration", length = 100)
    private String duration;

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

    @Column(name = "token", length = 255)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}