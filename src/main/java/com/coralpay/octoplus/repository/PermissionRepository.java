package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    List<Permission> findAllByIdIn(Collection<Long> ids);
    Optional<Permission> findByName(String name);
    List<Permission> findByNameIn(Set<String> names);
}
