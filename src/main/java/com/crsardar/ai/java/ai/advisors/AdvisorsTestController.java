package com.crsardar.ai.java.ai.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/ai-test")
public class AdvisorsTestController {

    @Autowired
    @Qualifier("geminiChatClient")
    private ChatClient geminiChatClient;

    @PostMapping("/advisors")
    public String sendMessage(@RequestBody String message) {

        log.info("sendMessage message: {}", message);

        return geminiChatClient.prompt()
                .advisors(new MyAdvisorsOne(), new MyAdvisorsTwo())
                .user(message)
                .call()
                .content();
    }
}
