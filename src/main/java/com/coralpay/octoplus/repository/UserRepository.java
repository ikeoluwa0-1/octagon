package com.coralpay.octoplus.repository;

import com.coralpay.octoplus.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {


    User findByUsername(String username);
    List<User> findByInstitutionIdIgnoreCase(String institutionId);


    Optional<User> findUserByUsername(String username);

    @Query("SELECT u FROM User u WHERE u.lockedDate IS NOT NULL")
    List<User> findLockedUsers();

    @Query("SELECT u FROM User u WHERE u.institutionId = :institutionId AND u.username like %:username%")
    List<User> findByInstitutionIdIgnoreCaseAndUsernameIgnoreCase(@Param("institutionId")String institutionId,
                                                                     @Param("username")String username);

    @Query("SELECT u FROM User u " +
            "WHERE ((:institutionId IS NULL) OR (:institutionId IS NOT NULL AND u.institutionId = :institutionId)) "+
            "AND ((:username IS NULL) OR (:username IS NOT NULL AND u.username = :username)) " +
            "AND ((:firstname IS NULL) OR (:firstname IS NOT NULL AND u.firstname = :firstname)) " +
            "AND ((:lastname IS NULL) OR (:lastname IS NOT NULL AND u.lastname = :lastname)) ")
    Page<User> searchUser(@Param("institutionId") String institutionId,
                                         @Param("username") String username,
                                         @Param("firstname") String firstname,
                                         @Param("lastname") String lastname,
                                         Pageable pageable);

    User findByResetToken(String resetToken);
}
