package com.spring.ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class ChatController {
    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String q) {
        return chatClient.prompt().user(q).call().content();
    }

    @GetMapping("/ask2")
    public String ask2(@RequestParam String domain, @RequestParam String question) {
        String template = "You are an expert in {domain}. Answer this question: {question} in 50 words.";
        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("domain", domain)
                        .param("question", question))
                .call()
                .content();
    }

    @GetMapping("/ask3")
    public String ask3(@RequestParam String domain, @RequestParam String question) {
        PromptTemplate promptTemplate = new PromptTemplate(new ClassPathResource("prompts/prompt1.st"));
        Prompt prompt = promptTemplate.create(Map.of(
                "domain", domain,
                "question", question));

        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> stream(@RequestParam String domain, @RequestParam String question) {
        PromptTemplate promptTemplate = new PromptTemplate(new ClassPathResource("prompts/prompt1.st"));
        Prompt prompt = promptTemplate.create(Map.of(
                "domain", domain,
                "question", question));

        return chatClient.prompt(prompt)
                .stream()
                .content();
    }
}
