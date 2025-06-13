package com.bookclub.controller;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.bookclub.data.Member;
import com.bookclub.repository.MemberRepository;

@Controller
@CrossOrigin(origins = "http://localhost:3000")
public class MemberQueryController{

    private MemberRepository memberRepository;

    public MemberQueryController(MemberRepository memberRepository){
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
    
    
}