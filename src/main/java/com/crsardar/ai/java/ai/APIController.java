package com.crsardar.ai.java.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai-test")
public class APIController {

    private final ChatClient chatClient;

    public APIController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/hello")
    public String hello() {
        return chatClient
                .prompt()
                .user("Hi, What is your name?")
                .call()
                .content();
    }

    @PostMapping("/conversation")
    public String conversation(@RequestBody String conversation) {

        return chatClient
                .prompt()
                .user(conversation)
                .call()
                .content();

    }
}
