package com.bookclub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
//@Data
@Table(name="MEMBER")
//@AllArgsConstructor
@Getter
@Setter
public class Member{

    /*
    type Member{
    member_id: ID!
    member_name: String!
    member_phone: String
    member_city: String
    }
    */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="MEMBER_ID")
    private Long id;

    @Column(name="MEMBER_NAME")
    private String memberName;

    @Column(name="MEMBER_PHONE")
    private String phone;

    @Column(name="MEMBER_EMAIL")
    private String email;


    @Column(name="MEMBER_CITY")
    private String city;

    @Column(name="zip_code")
    private String zipCode;

    @Column(name="PASSWORD_HASH")
    private String password_hash;

    @Column(name="ADDRESS1")
    private String address1;

    @Column(name="ADDRESS2")
    private String address2;

    @Column(name="ROLE")
    private String role;

    @Column(name="STATUS")
    private String status;

    @CreationTimestamp
    @Column(name = "registered_at", columnDefinition = "timestamp(6)", updatable = false, nullable = false)
    private String registered_at;
}
