package com.coralpay.jcard.repository;

import com.coralpay.jcard.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
}
