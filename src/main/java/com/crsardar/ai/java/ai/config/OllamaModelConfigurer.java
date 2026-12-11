package com.crsardar.ai.java.ai.config;

import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.observation.AdvisorObservationConvention;
import org.springframework.ai.chat.client.observation.ChatClientObservationConvention;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.chat.client.autoconfigure.ChatClientBuilderConfigurer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class OllamaModelConfigurer {

    @Value("${spring.ai.ollama.chat.base-url}")
    private String OLLAMA_BASE_URL;

    @Value("${spring.ai.ollama.api-key}")
    private String OLLAMA_API_KEY;

    @Value("${spring.ai.ollama.chat.options.model}")
    private String OLLAMA_CHAT_MODEL;

    @Value("${spring.ai.ollama.chat.options.temperature}")
    private Double OLLAMA_TEMPERATURE;

    @Bean
    public OpenAiChatModel ollamaChatModel(){

        log.info("ollamaChatModel(): Initializing OllamaChatModel");

        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(OLLAMA_BASE_URL)
                        .apiKey(OLLAMA_API_KEY)
                        .model(OLLAMA_CHAT_MODEL)
                        .temperature(OLLAMA_TEMPERATURE)
                        .build())
                .httpClientBuilderCustomizer(b -> b.interceptor(new LlmHttpLoggingInterceptor("ollama")))
                .build();
    }

    @Bean
    public ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") ChatModel chatModel,
                                       ChatClientBuilderConfigurer chatClientBuilderConfigurer,
                                       ObjectProvider<ObservationRegistry> observationRegistry,
                                       ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
                                       ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
                                       ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {

        ChatClient.Builder chatClientBuilder = ChatClient.builder(
                chatModel,
                observationRegistry.getIfUnique(() -> ObservationRegistry.NOOP),
                chatClientObservationConvention.getIfUnique(),
                advisorObservationConvention.getIfUnique(),
                toolCallingAdvisorBuilder.getIfAvailable()
        );

        log.info("ollamaChatClient(): Initializing OllamaChatClient");

        return chatClientBuilderConfigurer
                .configure(chatClientBuilder)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }
}
