package com.syamagents.controller;

import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.syamagents.service.SyamAIAgent;
import com.syamagents.service.OrderSupportAIAgent;

@RestController
@RequestMapping("/api/ai-support")
public class AiSupportController {

    private SyamAIAgent agent;

    private OrderSupportAIAgent orderSupportAIAgent;

    private final SupervisorAgent supervisorAgent;


    public AiSupportController(
            SyamAIAgent agent,
            OrderSupportAIAgent orderSupportAIAgent,
            SupervisorAgent supervisorAgent) {
        this.agent = agent;
        this.orderSupportAIAgent = orderSupportAIAgent;
        this.supervisorAgent = supervisorAgent;
    }

    @GetMapping
    public String chat(
            @RequestParam String message) {
        return agent.chat(message);
    }

    @GetMapping("/order")
    public String orderSupport(
            @RequestParam String message) {
        return orderSupportAIAgent.chat(message);
    }

    @GetMapping("/supervisor")
    public String supervisorSupport(
            @RequestParam String request) {
        return supervisorAgent.invoke(request);
    }
}
