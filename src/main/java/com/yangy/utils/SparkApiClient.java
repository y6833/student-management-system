package com.yangy.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 讯飞星火API客户端
 */
@Slf4j
@Component
public class SparkApiClient {

    @Value("${spark.appid:4ffb291a}")
    private String appId;

    @Value("${spark.apiKey:886f91b757ff2acf53ec9a8f0fa5692f}")
    private String apiKey;

    @Value("${spark.apiSecret:ZjJiYTJjOTQwY2M1ZWNiN2Q2MzZiMzBi}")
    private String apiSecret;

    @Value("${spark.url:wss://spark-api.xf-yun.com/v1.1/chat}")
    private String url;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 生成聊天回复
     * @param messages 消息列表
     * @return AI回复
     */
    public String generateChatResponse(List<Map<String, String>> messages) {
        try {
            // 构建请求参数
            Map<String, Object> requestBody = buildRequestBody(messages);

            // 获取鉴权头信息
            HttpHeaders headers = getAuthHeaders();

            // 创建HTTP请求
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            String apiUrl = url.replace("wss:", "https:"); // 将WebSocket URL转换为HTTP URL
            ResponseEntity<Map> responseEntity = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class);

            // 处理响应
            Map<String, Object> responseBody = responseEntity.getBody();
            if (responseBody != null) {
                Map<String, Object> payload = (Map<String, Object>) responseBody.get("payload");
                if (payload != null) {
                    Map<String, Object> choices = (Map<String, Object>) payload.get("choices");
                    if (choices != null) {
                        List<Map<String, Object>> text = (List<Map<String, Object>>) choices.get("text");
                        if (text != null && !text.isEmpty()) {
                            String content = (String) text.get(0).get("content");
                            if (content != null) {
                                return content;
                            }
                        }
                    }
                }
            }

            return "AI助手无法生成有效回复。";
        } catch (Exception e) {
            log.error("Error generating chat response", e);
            return "抱歉，AI助手暂时无法回应，请稍后再试。";
        }
    }

    /**
     * 生成文本
     * @param prompt 提示词
     * @return 生成的文本
     */
    public String generateText(String prompt) {
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);

        return generateChatResponse(messages);
    }

    /**
     * 构建请求体
     * @param messages 消息列表
     * @return 请求体
     */
    private Map<String, Object> buildRequestBody(List<Map<String, String>> messages) {
        Map<String, Object> requestBody = new HashMap<>();

        // 构建header
        Map<String, Object> header = new HashMap<>();
        header.put("app_id", appId);
        header.put("uid", UUID.randomUUID().toString().replace("-", ""));
        requestBody.put("header", header);

        // 构建parameter
        Map<String, Object> parameter = new HashMap<>();
        Map<String, Object> chat = new HashMap<>();
        chat.put("domain", "general");
        chat.put("temperature", 0.5);
        chat.put("max_tokens", 2048);
        parameter.put("chat", chat);
        requestBody.put("parameter", parameter);

        // 构建payload
        Map<String, Object> payload = new HashMap<>();
        Map<String, Object> message = new HashMap<>();
        message.put("text", messages);
        payload.put("message", message);
        requestBody.put("payload", payload);

        return requestBody;
    }

    /**
     * 获取鉴权头信息
     * @return 鉴权头信息
     */
    private HttpHeaders getAuthHeaders() {
        try {
            SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("GMT"));
            String date = format.format(new Date());

            String host = new URI(url).getHost();
            String path = new URI(url).getPath();
            if (path.isEmpty()) {
                path = "/";
            }

            String signatureOrigin = "host: " + host + "\n" +
                    "date: " + date + "\n" +
                    "POST " + path + " HTTP/1.1";

            Mac mac = Mac.getInstance("hmacsha256");
            mac.init(new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "hmacsha256"));
            byte[] signatureBytes = mac.doFinal(signatureOrigin.getBytes(StandardCharsets.UTF_8));
            String signature = Base64.getEncoder().encodeToString(signatureBytes);

            String authorizationOrigin = String.format("api_key=\"%s\", algorithm=\"hmac-sha256\", headers=\"host date request-line\", signature=\"%s\"",
                    apiKey, signature);
            String authorization = Base64.getEncoder().encodeToString(authorizationOrigin.getBytes(StandardCharsets.UTF_8));

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Accept", "application/json");
            headers.set("Host", host);
            headers.set("Date", date);
            headers.set("Authorization", authorization);

            return headers;
        } catch (Exception e) {
            log.error("Error generating auth headers", e);
            return new HttpHeaders();
        }
    }
}
