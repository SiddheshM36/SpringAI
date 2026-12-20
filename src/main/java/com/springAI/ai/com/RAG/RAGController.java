package com.springAI.ai.com.RAG;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/vi/rag")
@RequiredArgsConstructor
public class RAGController {

    private final RAGService ragService;
    private final PdfIngestionService pdfIngestionService;


    @PostMapping("/hardcoded-data/search")
    public String ragSearchHardCoded(@RequestParam String question) throws IOException {
        return ragService.ragSearchHardCoded(question);
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public String uploadPdf(@RequestParam("file") MultipartFile file) throws IOException {
        return pdfIngestionService.uploadPdf(file);
    }

    @PostMapping("/pdf/search")
    public String ragSearch(@RequestParam String question) throws IOException {
        return ragService.ragSearch(question);
    }


}
