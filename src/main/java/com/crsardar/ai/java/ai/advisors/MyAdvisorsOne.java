package com.crsardar.ai.java.ai.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

@Slf4j
public class MyAdvisorsOne implements BaseAdvisor {

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {

        log.debug("MyAdvisorsOne: before: getOrder() = {}", getOrder());

        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {

        log.debug("MyAdvisorsOne: after: getOrder() = {}", getOrder());

        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if(chatResponse == null || chatResponse.getResult() == null) {
            return chatClientResponse;
        }

        Generation generation = chatResponse.getResult();
        String text = generation.getOutput().getText();

        log.debug("MyAdvisorsOne: after: content = {}", text);

        return chatClientResponse;
    }
}
