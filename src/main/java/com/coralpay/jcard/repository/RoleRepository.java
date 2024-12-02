package com.coralpay.jcard.repository;

import com.coralpay.jcard.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
        Role findByName(String name);
}
