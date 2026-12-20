package com.springAI.ai.com.RAG;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfIngestionService {

    private final VectorStore vectorStore;

    public String uploadPdf(MultipartFile file) throws IOException {

        // 1. Validate PDF
        if (file.isEmpty()) {
            throw new IllegalArgumentException("PDF file is empty");
        }

        if (!file.getOriginalFilename()
                .toLowerCase()
                .endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files allowed");
        }

        // 2. Convert uploaded file into Resource
        ByteArrayResource resource =
                new ByteArrayResource(file.getBytes()) {

                    @Override
                    public String getFilename() {
                        return file.getOriginalFilename();
                    }
                };

        // 3. Extract text from PDF
        TikaDocumentReader reader =
                new TikaDocumentReader(resource);

        List<Document> documents = reader.get();

        if (documents.isEmpty()) {
            throw new IllegalArgumentException(
                    "No readable content found in PDF"
            );
        }

        // 4. Split extracted documents into chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(20)
                .withMinChunkSizeChars(100)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)
                .build();


        List<Document> chunks = splitter.apply(documents);

        // 5. Store chunks in Qdrant
        vectorStore.add(chunks);

        return "PDF uploaded successfully. Total chunks: "
                + chunks.size();
    }




}