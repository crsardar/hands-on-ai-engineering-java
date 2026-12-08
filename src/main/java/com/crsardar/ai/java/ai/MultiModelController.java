package com.crsardar.ai.java.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ai-test/multi-models")
public class MultiModelController {

    @Autowired
    @Qualifier("geminiChatClient")
    private ChatClient geminiChatClient;

    @Autowired
    @Qualifier("ollamaChatClient")
    private ChatClient ollamaChatClient;

    @PostMapping("/gemini")
    public String helloGemini(@RequestBody final String message) {

        log.info("helloGemini(): Calling Gemini");

        return geminiChatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @PostMapping("/ollama")
    public String helloOllama(@RequestBody final String message) {

        log.info("helloOllama(): Calling Ollama");

        return ollamaChatClient.prompt()
                .user(message)
                .call()
                .content();
    }

}
