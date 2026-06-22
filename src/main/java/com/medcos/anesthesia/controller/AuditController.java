package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.common.R;
import com.medcos.anesthesia.dto.task.AuditQueryDTO;
import com.medcos.anesthesia.entity.TaskAudit;
import com.medcos.anesthesia.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/page")
    public R<PageResult<TaskAudit>> page(AuditQueryDTO q) {
        return R.ok(auditService.page(q));
    }

    @GetMapping("/action-types")
    public R<Map<String, Object>> actionTypes() {
        return R.ok(auditService.actionSummary());
    }
}
