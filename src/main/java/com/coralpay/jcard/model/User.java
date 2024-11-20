package com.coralpay.jcard.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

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
    private String institutionId;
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
    private String role;
    private String resetToken;
    private LocalDateTime resetTokenExpirationDate;
}
