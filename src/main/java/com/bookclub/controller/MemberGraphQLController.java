package com.bookclub.controller;

import com.bookclub.dto.*;
import com.bookclub.security.JwtService;
import com.bookclub.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.bookclub.model.Member;
import com.bookclub.repository.MemberRepository;

import java.util.Map;

@Controller
@CrossOrigin(origins = "http://localhost:3000")
public class MemberGraphQLController{

    @Autowired
    private MemberService memberService;
    private MemberRepository memberRepository;
    private JwtService jwtService;

    public MemberGraphQLController(MemberRepository memberRepository, JwtService jwtService){
        this.memberRepository = memberRepository;
        this.jwtService = jwtService;
    }

    @QueryMapping
    public Iterable<Member> getMembers() {
        return memberRepository.findAll();
    }

    @QueryMapping
    public Member getMemberById(@Argument Long id) {
        return memberRepository.findById(id).orElse(null);
    }

    @MutationMapping(name = "registerMember")
    public MessageResponse registerMember(@Argument RegisterMemberInput input){
        System.out.println("Calling the registerMember from Controller");
        MessageResponse member = memberService.register(input);
        //String otp = memberService.generateAndSendOtp(member);
        return new MessageResponse("Registration initiated. Check your email for OTP");
    }

    @MutationMapping(name = "verifyOtp")
    public MessageResponse verifyOtp(@Argument String email, @Argument String otp){
        boolean status = memberService.verifyOtp(email, otp);
        if(status){
            return new MessageResponse("Email verified. Awaiting admin approval");
         }else{
            throw new RuntimeException("Invalid or expired OTP");
        }
    }

    @MutationMapping
    public Map<String, Object>  login(@Argument String email, @Argument String password){
        System.out.println("Calling the login from Controller");
        Member member = memberService.login(email, password);
        System.out.println("Member in the controller : " + member.getId());
        String jwt = jwtService.issueToken(member.getId(), member.getEmail(), member.getRole());
            return Map.of(
                    "accessToken", jwt,
                    "member", member,
                    "message", "Login successful"
            );
        //return new AuthPayload(member.accessToken(), member.member(), "Login successful");
//        if(member != null){
//            System.out.println("Member: " + member.getId());
//            String jwt = jwtService.issueToken(member.getId(), member.getEmail(), member.getRole());
//            return Map.of(
//                    "accessToken", jwt,
//                    "member", member,
//                    "message", "Login successful"
//            );
//            //return Map.of("status", "success");
//        }else{
//            throw new RuntimeException("Invalid credentials");
//        }
    }
    
    
}