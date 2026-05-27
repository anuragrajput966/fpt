package com.fpt.payload;

import lombok.Data;

@Data
public class PermissionDto {
    private Long permissionId;
    private String permissionName;
    private String moduleName;
    private String description;
}