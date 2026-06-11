package com.gluttonous.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gluttonous.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class WeChatClient {
    private final String appId;
    private final String appSecret;
    private final boolean mockEnabled;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public WeChatClient(
            @Value("${wechat.mini-program.app-id:}") String appId,
            @Value("${wechat.mini-program.app-secret:}") String appSecret,
            @Value("${wechat.mini-program.mock-enabled:false}") boolean mockEnabled,
            ObjectMapper objectMapper
    ) {
        this.appId = appId;
        this.appSecret = appSecret;
        this.mockEnabled = mockEnabled;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public WeChatSession code2Session(String code) {
        if (isBlank(appId) || isBlank(appSecret)) {
            if (mockEnabled) {
                return new WeChatSession("mock_openid_" + code, "mock_session_key_" + code, null);
            }
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "未配置 WX_APP_ID / WX_APP_SECRET");
        }

        URI uri = UriComponentsBuilder.fromUriString("https://api.weixin.qq.com/sns/jscode2session")
                .queryParam("appid", appId)
                .queryParam("secret", appSecret)
                .queryParam("js_code", code)
                .queryParam("grant_type", "authorization_code")
                .build()
                .toUri();

        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(8)).GET().build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "调用微信 code2Session 失败");
            }
            JsonNode json = objectMapper.readTree(response.body());
            if (json.has("errcode") && json.get("errcode").asInt() != 0) {
                throw new BusinessException(HttpStatus.UNAUTHORIZED, "微信登录失败：" + json.path("errmsg").asText());
            }
            String openId = json.path("openid").asText(null);
            String sessionKey = json.path("session_key").asText(null);
            if (isBlank(openId) || isBlank(sessionKey)) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "微信响应缺少 openid 或 session_key");
            }
            return new WeChatSession(openId, sessionKey, json.path("unionid").asText(null));
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "调用微信服务失败");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
