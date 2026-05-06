package com.simtrading.user.repository;

import com.simtrading.common.enums.KycStatus;
import com.simtrading.common.enums.UserStatus;
import com.simtrading.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    @Query("SELECT u FROM User u WHERE "
            + "(:keyword IS NULL OR u.phone LIKE %:keyword% OR u.realName LIKE %:keyword%) "
            + "AND (:kycStatus IS NULL OR u.kycStatus = :kycStatus) "
            + "AND u.status <> 'DELETED'")
    Page<User> searchUsers(@Param("keyword") String keyword,
                           @Param("kycStatus") KycStatus kycStatus,
                           Pageable pageable);
}
