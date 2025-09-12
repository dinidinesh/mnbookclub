package com.bookclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookclub.model.Member;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long>{
    boolean existsByEmail(String email);
    Optional<Member> findByEmail(String email);
    Optional<Member> findByEmailIgnoreCase(String email);

    List<Member> findAllByOrderByMemberNameAsc();
    // com.bookclub.repository.MemberRepository
    @Query("""
  select m from Member m
  where upper(coalesce(m.role,'USER')) = 'ADMIN'
  order by m.memberName asc
""")
    List<Member> findAdmins();
}