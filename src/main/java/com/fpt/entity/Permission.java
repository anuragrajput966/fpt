package com.fpt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "manage_permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permission_id")
    private Long permissionId;

    @Column(name = "permission_name", nullable = false, length = 200)
    private String permissionName;

    @Column(name = "module_name", nullable = false, length = 200)
    private String moduleName;

    @Column(name = "description", length = 250)
    private String description;

    @Column(name = "is_active", length = 10)
    private String isActive = "Yes";

    // Mapped by the 'permissions' field in the Role entity
    @ManyToMany(mappedBy = "permissions")
    private Set<Role> roles;

}