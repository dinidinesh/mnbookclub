package com.bookclub.dto;

// src/main/java/com/example/dto/EbookDto.java

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EbookDTO {
    private String ebookId;
    private String fileName;
    private String fileSize;
    private String downloadUrl;
}

