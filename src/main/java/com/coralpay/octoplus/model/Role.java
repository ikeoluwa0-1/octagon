package com.coralpay.octoplus.model;

import lombok.Data;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

    @Data
    @Entity
    @Table(name = "role")
    public class Role {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(unique = true, nullable = false)
        private String name;

        @ManyToMany(fetch = FetchType.EAGER)
        @JoinTable(
                name = "role_permission",
                joinColumns = @JoinColumn(name = "role_id"),
                inverseJoinColumns = @JoinColumn(name = "permission_id")
        )
        private Set<Permission> permissions = new HashSet<>();
    }
