package com.fpt.payload;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SemesterDto {

    private Long semId;

    @NotNull(message = "Semester fee is mandatory")
    @Min(value = 0, message = "Semester fee cannot be negative")
    private Double semFee;

    @NotBlank(message = "Semester name is mandatory")
    private String semName;

    private String certificateName;

    @NotBlank(message = "Semester code is mandatory")
    private String semCode;

    private String duration;
    private String isActive;
    private String isDelete;
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;
    private String token;
}