package com.bookclub.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Entity
@Table(name="MEMBER_OTP")
//@AllArgsConstructor
@Getter
@Setter
public class MemberOtp {
    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="ID")
    private Long id;

    @Column(name="MEMBER_id")
    private Long memberId;

    @Column(name="OTP_CODE")
    private String otpCode;

    @Column(name="EXPIRES_AT")
    private LocalDateTime expiresAt;

    @Column(name="member_email")
    private String memberEmail;

    public MemberOtp() {}

    public MemberOtp(Long memberId, String memberEmail, String otpCode, LocalDateTime expiresAt) {
        this.memberId = memberId;
        this.otpCode = otpCode;
        this.expiresAt = expiresAt;
        this.memberEmail = memberEmail;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
