package com.crsardar.ai.java.ai.config;

import io.micrometer.observation.ObservationRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.observation.AdvisorObservationConvention;
import org.springframework.ai.chat.client.observation.ChatClientObservationConvention;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.model.chat.client.autoconfigure.ChatClientBuilderConfigurer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;

import java.util.stream.Collectors;

@Slf4j
@Configuration
public class GeminiModelConfigurer {

    @Value("${spring.ai.gemini.chat.base-url}")
    private String GEMINI_BASE_URL;

    @Value("${spring.ai.gemini.api-key}")
    private String GEMINI_API_KEY;

    @Value("${spring.ai.gemini.chat.options.model}")
    private String GEMINI_MODEL;

    @Value("${spring.ai.gemini.chat.options.temperature}")
    private Double GEMINI_MODEL_TEMPERATURE;

    @Bean
    @Primary
    public ChatModel geminiChatModel() {

        log.info("geminiChatModel(): Initializing GeminiChatModel");

        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(GEMINI_BASE_URL)
                        .apiKey(GEMINI_API_KEY)
                        .model(GEMINI_MODEL)
                        .temperature(GEMINI_MODEL_TEMPERATURE)
                        .build())
                .httpClientBuilderCustomizer(b -> b.interceptor(new LlmHttpLoggingInterceptor("gemini")))
                .build();
    }


    @Bean
    @Primary
    public ChatClient geminiChatClient(@Qualifier("geminiChatModel") ChatModel chatModel,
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

        log.info("geminiChatClient(): Initializing GeminiChatClient");

        return chatClientBuilderConfigurer
                .configure(chatClientBuilder)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

}
