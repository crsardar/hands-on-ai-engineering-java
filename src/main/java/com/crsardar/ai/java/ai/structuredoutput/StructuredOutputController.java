package com.crsardar.ai.java.ai.structuredoutput;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai-test")
public class StructuredOutputController {

    @Autowired
    @Qualifier("geminiChatClient")
    private ChatClient geminiChatClient;


    @GetMapping("structured-outputs")
    public ActorsFilms  getStructuredOutput() {

        return geminiChatClient.prompt()
                .user("Generate the filmography of Tom Hanks. Please include all of his movies. According to their descending order of admiration.")
                .call()
                .entity(ActorsFilms.class, entityParamSpec -> entityParamSpec
                        .useProviderStructuredOutput()
                        .validateSchema());
    }
}
