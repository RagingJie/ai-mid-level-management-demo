package com.example.aimiddleware.agent;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final AgentService agentService;

    /** 创建 Agent HTTP 控制器。
     * @param agentService 处理对话业务的服务
     */
    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    /** 接收统一聊天接口的 JSON 请求并返回模型回答。
     * @param request 已通过参数校验的聊天请求
     * @return 模型回答及当前适配器标识
     */
    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return agentService.chat(request.message());
    }
}
