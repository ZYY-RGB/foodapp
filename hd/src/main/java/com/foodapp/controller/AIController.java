package com.foodapp.controller;

import com.foodapp.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AIController {

    private static final Logger logger = LoggerFactory.getLogger(AIController.class);

    // DeepSeek API 配置
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = "sk-a8676e07c1c54fc7bf5caa2a6ff04945";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * AI 聊天接口
     * POST /api/ai/chat
     */
    @PostMapping("/chat")
    public Result chat(@RequestBody Map<String, Object> request) {
        try {
            String userMessage = (String) request.get("message");
            List<Map<String, String>> history = (List<Map<String, String>>) request.get("history");

            if (userMessage == null || userMessage.trim().isEmpty()) {
                return Result.error(400, "消息内容不能为空");
            }

            logger.info("收到 AI 聊天请求: {}", userMessage);

            // 构建 DeepSeek API 请求
            Map<String, Object> deepseekRequest = new HashMap<>();
            deepseekRequest.put("model", "deepseek-chat");
            
            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 添加系统提示词
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "你是一个专业的美食助手，精通各种菜谱、烹饪技巧和营养知识。请用友好、专业的方式回答用户关于美食的问题。回答要详细、实用，包含具体的步骤和建议。");
            messages.add(systemMessage);
            
            // 添加历史对话（最多保留最近5轮对话）
            if (history != null && !history.isEmpty()) {
                int startIndex = Math.max(0, history.size() - 10);
                for (int i = startIndex; i < history.size(); i++) {
                    Map<String, String> msg = history.get(i);
                    messages.add(msg);
                }
            }
            
            // 添加当前用户消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);
            
            deepseekRequest.put("messages", messages);
            deepseekRequest.put("temperature", 0.7);
            deepseekRequest.put("max_tokens", 2000);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(API_KEY);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(deepseekRequest, headers);

            // 调用 DeepSeek API
            ResponseEntity<Map> response = restTemplate.exchange(
                DEEPSEEK_API_URL,
                HttpMethod.POST,
                entity,
                Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    String reply = message.get("content");

                    logger.info("AI 回复成功");

                    Map<String, String> result = new HashMap<>();
                    result.put("reply", reply);
                    return Result.success(result);
                }
            }

            logger.error("DeepSeek API 返回异常: {}", response.getBody());
            return Result.error(500, "AI 服务暂时不可用");

        } catch (Exception e) {
            logger.error("AI 聊天失败: ", e);
            return Result.error(500, "AI 服务异常: " + e.getMessage());
        }
    }
}
