package com.coralpay.octoplus.repository;


import com.coralpay.octoplus.model.VelocityProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VelocityProfileRepository extends JpaRepository<VelocityProfile, Long> {

}
