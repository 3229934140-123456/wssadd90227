package com.medcos.anesthesia.integration;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class WecomClient {

    @Value("${app.wecom.enabled:false}")
    private boolean enabled;

    @Value("${app.wecom.corp-id:}")
    private String corpId;

    @Value("${app.wecom.agent-id:}")
    private String agentId;

    @Value("${app.wecom.secret:}")
    private String secret;

    @Value("${app.wecom.base-url:https://qyapi.weixin.qq.com/cgi-bin}")
    private String baseUrl;

    private final AtomicReference<String> cachedToken = new AtomicReference<>();
    private final Map<String, LocalDateTime> tokenExpireMap = new ConcurrentHashMap<>();

    public String getAccessToken() {
        if (!enabled) return "mock-token";
        String existing = cachedToken.get();
        LocalDateTime expireAt = tokenExpireMap.get("default");
        if (StrUtil.isNotBlank(existing) && expireAt != null && expireAt.isAfter(LocalDateTime.now())) {
            return existing;
        }
        try {
            String url = baseUrl + "/gettoken?corpid=" + corpId + "&corpsecret=" + secret;
            HttpResponse resp = HttpRequest.get(url).timeout(5000).execute();
            JSONObject body = JSONUtil.parseObj(resp.body());
            if (body.getInt("errcode", -1) != 0) {
                log.warn("获取企业微信access_token失败: {}", body);
                return null;
            }
            String token = body.getStr("access_token");
            int expires = body.getInt("expires_in", 7200);
            cachedToken.set(token);
            tokenExpireMap.put("default", LocalDateTime.now().plusSeconds(expires - 300));
            return token;
        } catch (Exception e) {
            log.error("获取企业微信access_token异常", e);
            return null;
        }
    }

    public boolean sendTextToUsers(String userIds, String content) {
        if (!enabled) {
            log.info("[MOCK-企业微信][发送给用户:{}] {}", userIds, content);
            return true;
        }
        try {
            String token = getAccessToken();
            if (StrUtil.isBlank(token)) return false;
            Map<String, Object> payload = new HashMap<>();
            payload.put("touser", userIds);
            payload.put("msgtype", "text");
            payload.put("agentid", agentId);
            Map<String, String> text = new HashMap<>();
            text.put("content", content);
            payload.put("text", text);
            HttpResponse resp = HttpRequest.post(baseUrl + "/message/send?access_token=" + token)
                    .body(JSONUtil.toJsonStr(payload))
                    .contentType("application/json")
                    .timeout(5000)
                    .execute();
            JSONObject body = JSONUtil.parseObj(resp.body());
            int code = body.getInt("errcode", -1);
            if (code != 0) {
                log.warn("企业微信发送消息失败: {}", body);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("企业微信发送消息异常", e);
            return false;
        }
    }

    public boolean sendMarkdownToUsers(String userIds, String markdown) {
        if (!enabled) {
            log.info("[MOCK-企业微信][MD消息 用户:{}] {}", userIds, markdown);
            return true;
        }
        try {
            String token = getAccessToken();
            if (StrUtil.isBlank(token)) return false;
            Map<String, Object> payload = new HashMap<>();
            payload.put("touser", userIds);
            payload.put("msgtype", "markdown");
            payload.put("agentid", agentId);
            Map<String, String> md = new HashMap<>();
            md.put("content", markdown);
            payload.put("markdown", md);
            HttpResponse resp = HttpRequest.post(baseUrl + "/message/send?access_token=" + token)
                    .body(JSONUtil.toJsonStr(payload))
                    .contentType("application/json")
                    .timeout(5000)
                    .execute();
            JSONObject body = JSONUtil.parseObj(resp.body());
            return body.getInt("errcode", -1) == 0;
        } catch (Exception e) {
            log.error("企业微信发送MD消息异常", e);
            return false;
        }
    }

    public boolean sendWebhook(String webhookUrl, String markdown) {
        if (StrUtil.isBlank(webhookUrl)) return false;
        if (!enabled) {
            log.info("[MOCK-企业微信][群机器人] webhook={} content={}", webhookUrl, markdown);
            return true;
        }
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("msgtype", "markdown");
            Map<String, String> md = new HashMap<>();
            md.put("content", markdown);
            payload.put("markdown", md);
            HttpResponse resp = HttpRequest.post(webhookUrl)
                    .body(JSONUtil.toJsonStr(payload))
                    .contentType("application/json")
                    .timeout(5000)
                    .execute();
            JSONObject body = JSONUtil.parseObj(resp.body());
            return body.getInt("errcode", -1) == 0;
        } catch (Exception e) {
            log.error("企业微信群机器人发送异常", e);
            return false;
        }
    }
}
