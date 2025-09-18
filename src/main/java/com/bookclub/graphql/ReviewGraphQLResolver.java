package com.bookclub.graphql;



import com.bookclub.dto.CreateReviewInput;
import com.bookclub.dto.ReviewStats;
import com.bookclub.model.BookReview;
import com.bookclub.service.ReviewService;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Controller
public class ReviewGraphQLResolver {
    private final ReviewService service;

    public ReviewGraphQLResolver(ReviewService service) {
        this.service = service;
    }

    @QueryMapping
    public List<BookReview> reviewsByBook(@Argument String bookId,
                                          @Argument Boolean approvedOnly) {
        return service.list(bookId, approvedOnly == null ? true : approvedOnly);
    }

    @QueryMapping
    public ReviewStats reviewStats(@Argument String bookId) {
        return service.stats(bookId);
    }

    @MutationMapping
    public BookReview createReview(@Argument CreateReviewInput input, Principal principal) {
        // Derive memberId from your auth. Example:
        //Long memberId = getCurrentMemberIdFromPrincipal(principal);
        return service.create(input);
    }

//    private Long getCurrentMemberIdFromPrincipal(Principal principal) {
//        // TODO: adapt to your auth (JWT claims, SecurityContext, etc.)
//        // For now, assume principal.getName() is the memberId:
//        try {
//            return Long.valueOf(principal.getName());
//        } catch (Exception e) {
//            throw new RuntimeException("Unable to resolve memberId from Principal");
//        }
//    }
}

