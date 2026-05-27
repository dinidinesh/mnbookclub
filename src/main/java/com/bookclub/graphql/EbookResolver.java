package com.bookclub.graphql;
// src/main/java/com/example/graphql/EbookResolver.java

import com.bookclub.dto.EbookDTO;
import com.bookclub.service.S3Service;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import java.util.List;

@Controller
public class EbookResolver {

    private final S3Service s3Service;

    public EbookResolver(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @QueryMapping
    public List<EbookDTO> getEbooks() {
        return s3Service.listEbooks();
    }
}

