package com.crsardar.ai.java.ai.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

import java.util.List;

@Slf4j
public class MyAdvisorsTwo implements BaseAdvisor {

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {

        log.debug("MyAdvisorsTwo: before: getOrder() = {}", getOrder());

        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {

        log.debug("MyAdvisorsTwo: after: getOrder() = {}", getOrder());

        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if(chatResponse == null || chatResponse.getResult() == null) {
            return chatClientResponse;
        }

        Generation generation = chatResponse.getResult();
        String text = generation.getOutput().getText();

        log.debug("MyAdvisorsTwo: after: content = {}", text);

        AssistantMessage assistantMessage = new AssistantMessage("Please see logs for effect of Advisors.\n\n" + text);
        Generation newGeneration = new Generation(assistantMessage, generation.getMetadata());
        ChatResponse newChatResponse = ChatResponse.builder()
                .from(chatResponse)
                .generations(List.of(newGeneration))
                .build();


        return chatClientResponse.mutate()
                .chatResponse(newChatResponse)
                .build();
    }
}
