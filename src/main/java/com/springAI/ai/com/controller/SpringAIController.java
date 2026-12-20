package com.springAI.ai.com.controller;

import com.springAI.ai.com.model.ChatReq;
import com.springAI.ai.com.service.SpringAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.awt.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SpringAIController {

    private final SpringAIService springAIService;

    @PostMapping("/chat")
    public String chatWithAI(@RequestBody ChatReq chatReq) {
        System.out.println(chatReq);
        return springAIService.askToAI(chatReq.getQuestion());
    }

    //streaming AI response
    @GetMapping("/chat/stream")
    //run on chrome => http://localhost:8080/api/chat/stream?question=what%20is%20java
    public Flux<String> chatStream(@RequestParam String question) {
        System.out.println(question);
        return springAIService.askToAIStream(question);
    }

    //the above will run only for human but need frontend streaming response use below to integrate with angular or react
//    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)

    @GetMapping("/chat/memory")
    public String chatWithMemory(@RequestParam String message, @RequestHeader String userName){
        System.out.println(message);
        return springAIService.chatWithMemory(message, userName);
    }

}