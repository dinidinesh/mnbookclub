package com.bookclub.controller;

import com.bookclub.dto.*;
import com.bookclub.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.bookclub.model.Member;
import com.bookclub.repository.MemberRepository;

@Controller
@CrossOrigin(origins = "http://localhost:3000")
public class MemberGraphQLController{

    @Autowired
    private MemberService memberService;
    private MemberRepository memberRepository;

    public MemberGraphQLController(MemberRepository memberRepository){
        this.memberRepository = memberRepository;
    }

    @QueryMapping
    public Iterable<Member> getMembers() {
        return memberRepository.findAll();
    }

    @QueryMapping
    public Member getMemberById(@Argument Long id) {
        return memberRepository.findById(id).orElse(null);
    }

    @MutationMapping
    public MessageResponse registerMember(@Argument RegisterMemberInput input){
        MessageResponse member = memberService.register(input);
        //String otp = memberService.generateAndSendOtp(member);
        return new MessageResponse("Registration initiated. Check your email for OTP");
    }

    @MutationMapping
    public MessageResponse verifyOtp(@Argument String email, @Argument String otp){
        boolean status = memberService.verifyOtp(email, otp);
        if(status){
            return new MessageResponse("Email verified. Awaiting admin approval");
         }else{
            throw new RuntimeException("Invalid or expired OTP");
        }
    }
    
    
}