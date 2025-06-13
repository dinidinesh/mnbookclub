package com.bookclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookclub.data.Member;

public interface MemberRepository extends JpaRepository<Member, Long>{

}