package com.springAI.ai.com.service;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class SpringAIService {

    private final ChatClient normalChatClient;
    private final ChatClient memoryChatClient;

    public SpringAIService(
            @Qualifier("normalChatClient") ChatClient normalChatClient,
            @Qualifier("memoryChatClient") ChatClient memoryChatClient) {
        this.normalChatClient = normalChatClient;
        this.memoryChatClient = memoryChatClient;
    }

    // Normal chat - No memory
    public String askToAI(String question) {
        return normalChatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    // Streaming without memory
    public Flux<String> askToAIStream(String question) {
        return normalChatClient.prompt()
                .user(question)
                .stream()
                .content();
    }

    // Chat with memory
    public String chatWithMemory(String question, String conversationId) {
        return memoryChatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }


}