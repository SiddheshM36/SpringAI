package com.springAI.ai.com.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class SpringAIService {

    private final ChatClient chatClient;

    public SpringAIService(ChatClient.Builder builder) {
        this.chatClient = builder
                            .defaultSystem("You are the banking assistant of SBI and UBI. " +
                                    "If anyone ask for balance of SBI tell him 1000 rs you are having and if" +
                                    " asked for UBI tell visit eBiz app")
                            .build();
    }
    //normal chatClient
    public String chat(String question){
        return chatClient.prompt(question).call().content();
    }
    //message role -> prompt engineering -> prompt templates -> prompt stuffing -> spring AI advisors


    //chat options
    public String askToAI(String question){
        //you can set this in yaml also
        ChatOptions.Builder options = ChatOptions.builder()
                    .model("codellama")
                    .temperature(0.3)
                    .maxTokens(10);

            return chatClient
                    .prompt()
                    .user(question)
                    .options(options)
                    .call()
                    .content();
        }

    //chat streaming
    public Flux<String> askToAIStream(String question){
        return chatClient
                .prompt()
                .user(question)
                .stream().content();
    }
}



