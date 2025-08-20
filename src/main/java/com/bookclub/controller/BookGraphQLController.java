package com.bookclub.controller;

import com.bookclub.dto.CreateBookInput;
import com.bookclub.model.BookForm;
import com.bookclub.model.Member;
import com.bookclub.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.bookclub.model.Book;
import com.bookclub.repository.BookRepository;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//import static org.hibernate.boot.model.convert.internal.ConverterHelper.resolveMember;

@Controller
//@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class BookGraphQLController{
    //Controller
    private BookRepository bookRepository;
    private MemberRepository memberRepository;

    public BookGraphQLController(BookRepository bookRepository, MemberRepository memberRepository){
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
   }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // Allow empty string to bind to null for Long fields (ownerId, holdingMemberId, borrowerId)
        binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
    }

     @QueryMapping
    public Iterable<Book> getBooks() {
        return bookRepository.findAll();
    }

    @QueryMapping
    public Book getBookById(@Argument String id) {
        return bookRepository.findById(id).orElse(null);
    }

    @GetMapping("/books/new")
    public String showCreateForm(Model model) {
        List<Member> members = memberRepository.findAllByOrderByMemberNameAsc(); // or findAll()
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("members", members);
        return "bookcreate"; // resolves to bookcreate.jspx
    }

    // Variant A: schema uses an input object
    @MutationMapping
    @Transactional
    public Book createBook(@Argument CreateBookInput input) {
        if (input.bookId() == null || input.bookId().isBlank()) {
            throw new IllegalArgumentException("Book ID (sticker) is required");
        }
        if (bookRepository.existsById(input.bookId())) {
            throw new IllegalArgumentException("Book ID already exists: " + input.bookId());
        }
        System.out.println("Input Owner ID: " + input.ownerId());
        System.out.println(" Input holding member id " + input.holdingMemberId());
        Member owner = resolveMember(input.ownerId());
        Member holding = resolveMember(input.holdingMemberId());
        Member borrower = resolveMember(input.borrowerId());
        System.out.println("Resolved Member while creating a book : "+ owner.getEmail());
        System.out.println("Book Description in controller : "+ input.bookDescr());
        Book book = Book.builder()
                .bookId(input.bookId().trim())
                .bookName(input.bookName())
                .authorName(input.authorName())
                .bookDescription(input.bookDescr())
                .owner(owner)
                .holdingMember(holding)
                .borrower(borrower)
                .build();

        return bookRepository.save(book);
    }

    private Member resolveMember(String id) {
        System.out.println("Resolved Member while creating a book : "+ id);
        if (id == null) return null;
        return memberRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new IllegalArgumentException("Invalid memberId: " + id));
    }

}