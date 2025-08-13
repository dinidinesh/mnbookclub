package com.bookclub.service;

import com.bookclub.security.JwtService;
import com.bookclub.service.EmailsService;
import com.bookclub.model.Member;
import com.bookclub.model.MemberOtp;
import com.bookclub.dto.RegisterMemberInput;
import com.bookclub.repository.MemberOtpRepository;
import com.bookclub.repository.MemberRepository;
import com.bookclub.service.errors.AccountNotVerifiedException;
import com.bookclub.service.errors.EmailAlreadyRegisteredException;
import com.bookclub.service.errors.InvalidCredentialsException;
import com.bookclub.service.errors.OtpNotVerifiedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import com.bookclub.dto.*;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {
    @Autowired private MemberRepository memberRepository;
    @Autowired private MemberOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;

    private final TemplatedEmailService templatedEmailService;


    public MemberService(PasswordEncoder passwordEncoder, TemplatedEmailService templatedEmailService) {
        this.passwordEncoder = passwordEncoder;
        this.templatedEmailService = templatedEmailService;
    }

    private EmailsService emailService;

    /** 1. Register Member and Send OTP */
    public MessageResponse register(RegisterMemberInput input) {
        System.out.println("Registering member");
        if (memberRepository.existsByEmail(input.email())) {
            System.out.println("Email already registered");
            throw new EmailAlreadyRegisteredException("Email already registered");
            //return new MessageResponse("Email already registered.");
        }

        Member member = new Member();
        member.setMemberName(input.memberName());
        member.setEmail(input.email());
        member.setPhone(input.phone());
        member.setCity(input.city());
        member.setAddress1(input.address1());
        member.setAddress2(input.address2());
        member.setPassword_hash(passwordEncoder.encode(input.password()));
        member.setRole("USER");
        member.setStatus("PENDING_EMAIL");
        System.out.println("Member created");
        member = memberRepository.save(member);
        System.out.println("Member saved");

        // Generate OTP
        Random random = new Random();
        String otp = String.format("%06d", random.nextInt(999999));
        MemberOtp memberOtp = new MemberOtp(member.getId(), member.getEmail(), otp, LocalDateTime.now().plusMinutes(5));
        System.out.println("Member OTP created");
        otpRepository.save(memberOtp);
        System.out.println("Member OTP saved");
        System.out.println("Member OTP being sent");
        // Send email
        templatedEmailService.sendOtp(member.getEmail(), member.getMemberName(), otp);
        //emailService.sendOtpEmail(member.getEmail(), otp);
        System.out.println("Email sent");
        return new MessageResponse("Registration successful. Please verify your email with the OTP sent.");
    }

    @Transactional // <-- ensure a real transaction for update + delete
    public boolean verifyOtp(String email, String otp){
        Member member = memberRepository.findByEmail(email).orElseThrow();
        System.out.println("Member found" + member.getId());
        MemberOtp otpEntity = otpRepository.findFirstByMemberIdOrderByExpiresAtDesc(member.getId()).orElseThrow();
        System.out.println("OTP found" + otpEntity.getOtpCode());
        if(otpEntity.getOtpCode().equals(otp) && otpEntity.getExpiresAt().isAfter(LocalDateTime.now())){
            member.setStatus( "PENDING_ADMIN_APPROVAL");
            memberRepository.save(member);
            //Delete the OTP after verification.
            otpRepository.deleteByMemberId(member.getId());
            return true;
        }
        return false;

    }

    public Member login(String email, String password) {
        Member member = memberRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));
        System.out.println("Member found" + member.getId());
        if (!passwordEncoder.matches(password, member.getPassword_hash())) {
            System.out.println("Password does not match");
            throw new InvalidCredentialsException("Invalid email or password.");
        }
        if(!"APPROVED".equals(member.getStatus())){
            if("PENDING_ADMIN_APPROVAL".equals(member.getStatus())){
                System.out.println("Account not approved yet");
                throw new AccountNotVerifiedException("Account not approved yet");
            }else if("PENDING_EMAIL".equals(member.getStatus())){
                System.out.println("OTP not verified");
                throw new OtpNotVerifiedException(
                    "Please verify your email with the OTP sent.");
            }else{
                throw new RuntimeException("Unknown account status: " + member.getStatus());
            }
        }

        System.out.println("Login successful");
        return member;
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
