package com.bookclub.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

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
    private Long member_id;

    @Column(name="MEMBER_NAME")
    private String member_name;

    @Column(name="MEMBER_PHONE")
    private String member_phone;

    @Column(name="MEMBER_CITY")
    private String member_city;
}
