package com.bookclub.controller;
// src/main/java/com/example/controller/EbookController.java


import com.bookclub.dto.EbookDTO;
import com.bookclub.service.S3Service;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/ebooks")
public class EbookController {

    private final S3Service s3Service;

    public EbookController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @GetMapping
    public ResponseEntity<List<EbookDTO>> getAllEbooks() {
        List<EbookDTO> ebooks = s3Service.listEbooks();
        return ResponseEntity.ok(ebooks);
    }
}

