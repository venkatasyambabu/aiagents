package com.syamagents.service;


import dev.langchain4j.service.spring.AiService;

@AiService
public interface SyamAIAgent {

    String chat(String message);
}