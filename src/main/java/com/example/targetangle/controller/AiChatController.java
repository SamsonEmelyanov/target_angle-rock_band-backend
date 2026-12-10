package com.example.targetangle.controller;

import com.example.targetangle.model.AssistantResponse;
import com.example.targetangle.shop.commonDataService.service.interfaces.SupportAssistant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AiChatController {

    private final SupportAssistant assistant;

    @PostMapping(value = "/ask-ai", produces = MediaType.APPLICATION_JSON_VALUE)
    public AssistantResponse chat(@RequestBody Map<String, String> payload) {
        String prompt = payload.get("prompt");
        var modelResponse = assistant.chat(prompt);
        log.info("Ответ от ИИ-модели: {}", modelResponse);
        return modelResponse;
    }
}