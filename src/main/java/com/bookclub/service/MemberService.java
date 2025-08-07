package com.bookclub.service;

import com.bookclub.model.Member;
import com.bookclub.model.MemberOtp;
import com.bookclub.dto.RegisterMemberInput;
import com.bookclub.repository.MemberOtpRepository;
import com.bookclub.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import com.bookclub.dto.*;

@Service
public class MemberService {
    @Autowired private MemberRepository memberRepository;
    @Autowired private MemberOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    private EmailService emailService;

    /** 1. Register Member and Send OTP */
    public MessageResponse register(RegisterMemberInput input) {
        if (memberRepository.existsByEmail(input.email())) {
            return new MessageResponse("Email already registered.");
        }

        Member member = new Member();
        member.setMemberName(input.name());
        member.setEmail(input.email());
        member.setPhone(input.phone());
        member.setCity(input.city());
        member.setPassword_hash(passwordEncoder.encode(input.password()));
        member.setRole("USER");
        member.setStatus("PENDING_EMAIL");

        member = memberRepository.save(member);

        // Generate OTP
        Random random = new Random();
        String otp = String.format("%06d", random.nextInt(999999));
        MemberOtp memberOtp = new MemberOtp(member.getEmail(), otp, LocalDateTime.now().plusMinutes(5));
        otpRepository.save(memberOtp);

        // Send email
        emailService.sendOtpEmail(member.getEmail(), otp);

        return new MessageResponse("Registration successful. Please verify your email with the OTP sent.");
    }

    public boolean verifyOtp(String email, String otp){
        Member member = memberRepository.findByEmail(email).orElseThrow();
        MemberOtp otpEntity = otpRepository.findLatestByMemberId(member.getId()).orElseThrow();
        if(otpEntity.getOtpCode().equals(otp) && otpEntity.getExpiresAt().isAfter(LocalDateTime.now())){
            member.setStatus( "PENDING_ADMIN_APPROVAL");
            memberRepository.save(member);
            return true;
        }
        return false;

    }

//    /** 3. Approve Member (Super Admin only) */
//    public MessageResponse approveMember(Long memberId) {
//        Optional<Member> memberOpt = memberRepository.findById(memberId);
//        if (memberOpt.isEmpty()) {
//            return new MessageResponse("Member not found.");
//        }
//
//        Member member = memberOpt.get();
//        member.setStatus("APPROVED");
//        memberRepository.save(member);
//
//        return new MessageResponse("Member approved successfully.");
//    }
//
//    /** 4. Fetch Pending Members for Admin Approval */
//    public List<Member> getPendingMembers() {
//        return memberRepository.findAll().stream()
//                .filter(m -> "PENDING_ADMIN_APPROVAL".equals(m.getStatus()))
//                .toList();
//    }
//
//    /** 5. Login (Optional JWT Generation) */
//    public MessageResponse login(LoginInput input) {
//        Optional<Member> memberOpt = memberRepository.findByEmail(input.email());
//        if (memberOpt.isEmpty()) {
//            return new MessageResponse("Invalid email or password.");
//        }
//
//        Member member = memberOpt.get();
//        if (!passwordEncoder.matches(input.password(), member.getPasswordHash())) {
//            return new MessageResponse("Invalid email or password.");
//        }
//
//        if (!"APPROVED".equals(member.getStatus())) {
//            return new MessageResponse("Account not approved yet.");
//        }
//
//        // Optionally return JWT instead of a simple message
//        return new MessageResponse("Login successful! Role: " + member.getRole());
//    }
}
