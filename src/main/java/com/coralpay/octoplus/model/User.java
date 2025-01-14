package com.coralpay.octoplus.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "user", indexes = {
        @Index(name = "idx_id", columnList = "id"),
        @Index(name = "idx_username", columnList = "username")
})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private Long institutionId;
    @Column(unique = true, nullable = false)
    private String username;
    private String password;
    private String firstname;
    private String lastname;
    private Boolean isActive;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private LocalDateTime passwordChangedDate;
    private LocalDateTime lockedDate;
    private LocalDateTime failedLoginDate;
    private LocalDateTime lastLoginDate;
    private Boolean loginStatus;
    private Integer loginAttempt;
    private String resetToken;
    private LocalDateTime resetTokenExpirationDate;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    public boolean hasRole(String roleName) {
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return roles.stream().anyMatch(role -> role.getName().equalsIgnoreCase(roleName));
    }
}
