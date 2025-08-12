package com.bookclub.repository;

import com.bookclub.model.MemberOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MemberOtpRepository extends JpaRepository<MemberOtp, Long> {
    // gets the latest by expiresAt
    Optional<MemberOtp> findFirstByMemberIdOrderByExpiresAtDesc(Long memberId);

    // handy for cleanup on success
    void deleteByMemberId(Long memberId);
}
