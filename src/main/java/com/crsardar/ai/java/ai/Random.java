package com.crsardar.ai.java.ai;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ChatModelCallAdvisor;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

import java.util.function.Consumer;

public class Random {

    CallAdvisor callAdvisor;
    CallAdvisorChain callAdvisorChain;

    BaseAdvisor advisor;
    ChatModelCallAdvisor chatModelCallAdvisor;

    Consumer consumer;

    public void randomMethod(ChatClient chatClient) {

        chatClient.prompt()
                .user("Do something great.")
                .call()
                .entity(GreatWork.class, spec ->
                        spec
                                .validateSchema()
                                .useProviderStructuredOutput());

    }

    public static class GreatWork {

    }
}
