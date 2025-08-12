package com.selina.chatplatform.controller;

import io.github.pigmesh.ai.deepseek.core.DeepSeekClient;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionRequest;
import io.github.pigmesh.ai.deepseek.core.chat.ChatCompletionResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private DeepSeekClient deepSeekClient;

    @PostMapping(value = "/ask", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<AIResponse> ask(@RequestBody AIRequest aiRequest) {
        // 创建 ChatCompletionRequest
        ChatCompletionRequest request = ChatCompletionRequest.builder()
                .model("deepseek-ai/DeepSeek-V3") // 可以根据需要选择模型
                .addUserMessage(aiRequest.getQuestion()) // 添加用户问题
                .build();

        // 调用 DeepSeekClient 获取响应
        ChatCompletionResponse response = deepSeekClient.chatCompletion(request).execute();

        // 映射响应到自定义的 AIResponse
        return Mono.just(mapToAIResponse(response));
    }

    private AIResponse mapToAIResponse(ChatCompletionResponse response) {
        // 如果响应为空或没有可供选择的内容
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            return new AIResponse("AI response is incomplete or invalid.");
        }

        // 尝试获取 AI 的回答内容
        String answer = response.choices().get(0).message().content(); // 假设返回的结构与您的 API 文档相符
        return new AIResponse(answer != null ? answer : "AI response is incomplete or invalid.");
    }

    @Setter
    @Getter
    public static class AIRequest {
        private String question; // 用户输入的问题
    }

    @Setter
    @Getter
    public static class AIResponse {
        private String answer; // AI 的回答

        public AIResponse(String answer) {
            this.answer = answer;
        }
    }
}