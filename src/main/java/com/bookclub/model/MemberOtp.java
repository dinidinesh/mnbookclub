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

    @Column(name="MEMBER_EMAIL")
    private String memberId;

    @Column(name="OTP_CODE")
    private String otpCode;

    @Column(name="EXPIRES_AT")
    private LocalDateTime expiresAt;

    public MemberOtp() {}

    public MemberOtp(String memberId, String otpCode, LocalDateTime expiresAt) {
        this.memberId = memberId;
        this.otpCode = otpCode;
        this.expiresAt = expiresAt;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
