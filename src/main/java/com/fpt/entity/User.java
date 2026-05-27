package com.fpt.entity;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails; // <-- ADDED IMPORT

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "manage_user")
public class User implements UserDetails { // <-- ADDED 'implements UserDetails'

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @NotBlank(message = "User name cannot be blank")
    @Size(max = 200, message = "User name cannot exceed 200 characters")
    @Column(name = "user_name", length = 200)
    private String userName;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Must be a valid email address")
    @Column(name = "email", length = 250)
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Column(name = "password", length = 200)
    private String password;

    @Column(name = "contact", length = 100)
    private String contact;

    @Column(name = "department", length = 200)
    private String department;

    @Column(name = "designation", length = 200)
    private String designation;

    @Builder.Default
    @Column(name = "is_active", length = 20)
    private String isActive = "Yes";

    @Builder.Default
    @Column(name = "is_delete", length = 20)
    private String isDelete = "No";

    @Column(name = "created_at", length = 50)
    private String createdAt;

    @Column(name = "created_by", length = 200)
    private String createdBy;

    @Column(name = "updated_at", length = 50)
    private String updatedAt;

    @Column(name = "updated_by", length = 200)
    private String updatedBy;

    // --- Relationship Mapping ---
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", referencedColumnName = "role_id")
    private Role role;

    // --- UserDetails Interface Methods ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // FIXED: Extracting the ID from the Role object. 
        // Assuming your Role entity has a getRoleId() method.
        String authority = (role != null) ? "ROLE_" + role.getRoleId() : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(authority));
    }

    // --- Explicit Getters/Setters to fix Lombok Conflict ---
    public String getUserName() {
        return this.userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() {
        // Spring Security will automatically reject the login if this returns false
        return "Yes".equalsIgnoreCase(this.isActive);
    }
}