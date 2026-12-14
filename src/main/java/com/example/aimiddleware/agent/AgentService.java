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

    /** 创建 Agent 业务服务并注入统一 AI 网关和安全处理器。
     * @param aiGateway 当前配置选中的模型适配器
     * @param safetyService 调用前过滤及返回后脱敏服务
     */
    public AgentService(AiGateway aiGateway, ContentSafetyService safetyService) {
        this.aiGateway = aiGateway;
        this.safetyService = safetyService;
    }

    /** 过滤用户输入，调用统一网关生成回答，并脱敏结果和记录耗时日志。
     * @param message 用户提出的问题
     * @return 包含回答文本和底座标识的响应
     */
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
