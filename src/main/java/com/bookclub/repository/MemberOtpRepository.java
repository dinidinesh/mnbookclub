package com.bookclub.repository;

import com.bookclub.model.MemberOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MemberOtpRepository extends JpaRepository<MemberOtp, Long> {
    @Query("SELECT o FROM MemberOtp o WHERE o.memberId = :memberId ORDER BY o.expiresAt DESC LIMIT 1")
    Optional<MemberOtp> findLatestByMemberId(Long memberId);
}
