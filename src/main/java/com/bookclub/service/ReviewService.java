package com.bookclub.service;




import com.bookclub.dto.CreateReviewInput;
import com.bookclub.dto.ReviewStats;
import com.bookclub.model.BookReview;
import com.bookclub.repository.BookReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {
    private final BookReviewRepository repo;
    //private final MailService mail;
    private final TemplatedEmailService mail;

    public ReviewService(BookReviewRepository repo, TemplatedEmailService mail) {
        this.repo = repo;
        this.mail = mail;
    }

    public List<BookReview> list(String bookId, boolean approvedOnly) {
        if (approvedOnly) {
            return repo.findByBookIdAndApprovedOrderByCreatedAtDesc(bookId, true);
        }
        // if you ever expose pending/past, add another repo method
        return repo.findByBookIdAndApprovedOrderByCreatedAtDesc(bookId, false);
    }

    public ReviewStats stats(String bookId) {
        long count = repo.countApprovedByBookId(bookId);
        double avg = repo.avgApprovedRating(bookId);
        return new ReviewStats((int) count, avg);
    }

    @Transactional
    public BookReview create(CreateReviewInput input) {
        if (input.rating() != null && (input.rating() < 1 || input.rating() > 5)) {
            throw new IllegalArgumentException("Rating must be 1..5");
        }
        System.out.println("Creating review for bookId=" + input.bookId() + " by memberId=" + input.userId());
        BookReview r = new BookReview();
        r.setBookId(input.bookId());
        r.setMemberId(Long.valueOf(input.userId())); // derive from auth!
        r.setContent(input.content());
        r.setRating(input.rating());
        r.setApproved(false);
        BookReview saved = repo.save(r);

        String preview = saved.getContent().length() > 240
                ? saved.getContent().substring(0, 240) + "..."
                : saved.getContent();
        //mail.sendNewReviewEmail(saved.getBookId(), saved.getMemberId(), saved.getRating(), preview);
        return saved;
    }
}

