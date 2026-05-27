package com.fpt.payload;

import lombok.Data;
import java.util.Set;

@Data
public class RoleDto {
    private Long roleId;
    private String roleName;
    // ModelMapper will automatically convert the Set<Permission> 
    // from your Entity into a Set<PermissionDto> here!
    private Set<PermissionDto> permissions; 
}
