package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping
public class IndexController {

    @GetMapping
    public R<Map<String, Object>> index() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "anesthesia-timer");
        info.put("description", "医美连锁麻药敷贴计时统一后端服务");
        info.put("version", "1.0.0");
        info.put("serverTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        info.put("modules", new String[]{"门店配置", "项目规则", "计时任务", "消息分发", "超时告警", "操作审计", "总部统计"});
        info.put("apiPrefix", "/api");
        return R.ok(info);
    }

    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("status", "UP");
        info.put("timestamp", System.currentTimeMillis());
        return R.ok(info);
    }
}
