// src/main/java/com/bookclub/graphql/MemberFieldResolver.java
package com.bookclub.graphql;

import com.bookclub.model.Member;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MemberFieldResolver {

    // Map SDL field "memberId" -> entity.getId()
    @SchemaMapping(typeName = "Member", field = "memberId")
    public Long resolveMemberId(Member member) {
        return member.getId(); // or member.getMemberId() if that's the actual getter
    }
}
