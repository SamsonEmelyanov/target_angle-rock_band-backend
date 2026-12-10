package com.example.targetangle.config;

import com.example.targetangle.service.ChatMessageService;
import com.example.targetangle.shop.commonDataService.service.interfaces.CommonDataService;
import com.example.targetangle.shop.commonDataService.service.interfaces.SupportAssistant;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AiConfig {

    @Value("${amvera.base-url}")
    private String baseUrl;

    @Value("${amvera.api-key}")
    private String apiKey;

    @Value("${amvera.model-name}")
    private String modelName;


    @Bean
    public ChatModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    @Bean
    public SupportAssistant supportAssistant(ChatModel model, CommonDataService commonDataTools, ChatMessageService chatMessagesTools) {
        // Вручную связываем интерфейс, модель и бин с методами @Tool
        return AiServices.builder(SupportAssistant.class)
                .chatModel(model)
                .tools(commonDataTools, chatMessagesTools)
                .build();
    }
}