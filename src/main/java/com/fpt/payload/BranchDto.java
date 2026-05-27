package com.fpt.payload;

import lombok.Data;

@Data
public class BranchDto {
    private Long branchId;
    private String branchName;
    private String branchCode;
    private String prefixRegno;
    private String isActive = "Yes";
    private String isDelete = "No";
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;
}