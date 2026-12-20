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

    public String ragSearch(String question) throws IOException {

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
}
