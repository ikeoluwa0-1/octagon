package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface RoleRepository extends JpaRepository<Role, Long> {
        Role findByName(String name);

        List<Role> findByNameIn(Set<String> names);
}
