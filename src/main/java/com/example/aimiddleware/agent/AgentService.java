package com.example.aimiddleware.agent;

import com.example.aimiddleware.gateway.AiGateway;
import com.example.aimiddleware.security.ContentSafetyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AgentService {
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    private final AiGateway aiGateway;
    private final ContentSafetyService safetyService;

    public AgentService(AiGateway aiGateway, ContentSafetyService safetyService) {
        this.aiGateway = aiGateway;
        this.safetyService = safetyService;
    }

    public ChatResponse chat(String message) {
        long started = System.nanoTime();
        boolean success = false;
        try {
            String safeInput = safetyService.filterInput(message);
            String answer = aiGateway.chat("你是一个有帮助的中文助手。", safeInput);
            success = true;
            return new ChatResponse(safetyService.sanitizeOutput(answer), aiGateway.providerName());
        } finally {
            log.info("ai_call operation=agent_chat provider={} success={} latency_ms={}",
                    aiGateway.providerName(), success, (System.nanoTime() - started) / 1_000_000);
        }
    }
}
