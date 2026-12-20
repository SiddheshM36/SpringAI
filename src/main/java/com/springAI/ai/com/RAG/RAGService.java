package com.springAI.ai.com.RAG;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RAGService {

    private final VectorStore vectorStore;

    @Qualifier("normalChatClient")
    private final ChatClient chatClient;

    private final ResourceLoader resourceLoader;

    RAGService(VectorStore vectorStore,
               @Qualifier("normalChatClient") ChatClient chatClient,
               ResourceLoader resourceLoader){
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
        this.resourceLoader = resourceLoader;
    }

    public String ragSearchHardCoded(String question) throws IOException {

        // R -> Retrieval query from vector store based on user prompt
        // A -> Argumentation => jo mera SearchRequest hai voh
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)   //retrive top 3 relevant documents from vector store
                        .similarityThreshold(0.5)  //search for documents with similarity match above 0.5
                        .build()
        );

/*        if(documents.isEmpty()){
            return "Information not available in knowledge base.";
        }*/

        documents.forEach(doc ->
                log.info("Retrieved context: {}", doc.getText())
        );

        //prepare context
        String context =  documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        //Load system prompt from .st file
        Resource resource = resourceLoader.getResource(
                "classpath:templates/systemDataPrompt.st"
        );

        String template;

        try (var inputStream = resource.getInputStream()) {
            template = new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        // 5. Create actual System Message
        SystemPromptTemplate systemTemplate =
                new SystemPromptTemplate(template);

        Message systemMessage = systemTemplate.createMessage(
                Map.of("context", context)
        );

        // 6. Create User Message
        Message userMessage = new UserMessage(question);

        // 7. Combine both messages
        Prompt prompt = new Prompt(
                List.of(systemMessage, userMessage)
        );


        // G -> Generation (generate answer using LLM) => feed the prompt + retrived data to LLM
        return chatClient.prompt(prompt).call().content();
    }


    // SEARCH FROM PDF
    public String ragSearch(String question) {

        // 1. Search relevant chunks from Qdrant
        List<Document> documents =
                vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(question)
                                .topK(4)
                                .similarityThreshold(0.5)
                                .build()
                );

        log.info("Retrieved documents count: {}", documents.size());

        documents.forEach(doc -> {
            log.info("Retrieved content: {}", doc.getText());
        });

        // 2. If no documents found
        if (documents == null || documents.isEmpty()) {
            return "Information not available in knowledge base.";
        }

        // 3. Prepare context
        String context = documents.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // 4. Give context and question to LLM
        String systemPrompt = """
                You are a technical assistant.

                Answer ONLY using the provided context.

                Context:
                %s

                Rules:
                1. Do not use external knowledge.
                2. Do not assume or invent information.
                3. If the answer is not available in context,
                   respond exactly:
                   Information not available in knowledge base.
                4. Give a clear and concise answer.
                """.formatted(context);



        // 5. Generate answer
        return chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .call()
                .content();
    }

}
