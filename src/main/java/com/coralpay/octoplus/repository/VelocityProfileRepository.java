package com.coralpay.octoplus.repository;


import com.coralpay.octoplus.model.VelocityProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VelocityProfileRepository extends JpaRepository<VelocityProfile, Long> {

    VelocityProfile findVelocityProfileById(Long id);

    VelocityProfile findByName(String name);

    @Query("SELECT v FROM VelocityProfile v " +
            "WHERE ((:name IS NULL) OR (:name IS NOT NULL AND v.name = :name)) ")
    Page<VelocityProfile> searchVelocityProfile(@Param("name") String name, Pageable pageable);

    @Query("SELECT v.jcardVelocityProfileId FROM VelocityProfile v WHERE v.id = :id")
    Long findJcardVelocityProfileIdById(Long id);


}
