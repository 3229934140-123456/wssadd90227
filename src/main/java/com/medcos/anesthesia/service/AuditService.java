package com.medcos.anesthesia.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medcos.anesthesia.common.Constants;
import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.dto.task.AuditQueryDTO;
import com.medcos.anesthesia.entity.TaskAudit;
import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.mapper.TaskAuditMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final TaskAuditMapper auditMapper;
    private final ObjectMapper objectMapper;

    public void recordCreate(TimerTask task, String operatorId, String operatorName, Integer operatorRole) {
        save(task, Constants.AUDIT_CREATE, "创建任务", null, task, null, "系统/手动创建计时任务",
                operatorId, operatorName, operatorRole);
    }

    public void recordExtend(TimerTask before, TimerTask after, int addedMinutes, String reason,
                             String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_EXTEND, "任务加时", before, after, addedMinutes, reason,
                operatorId, operatorName, operatorRole);
    }

    public void recordPause(TimerTask before, TimerTask after, String reason,
                            String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_PAUSE, "任务暂停", before, after, null, reason,
                operatorId, operatorName, operatorRole);
    }

    public void recordResume(TimerTask before, TimerTask after, String reason,
                             String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_RESUME, "任务恢复", before, after, null, reason,
                operatorId, operatorName, operatorRole);
    }

    public void recordCancel(TimerTask before, TimerTask after, String reason,
                             String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_CANCEL, "任务取消", before, after, null, reason,
                operatorId, operatorName, operatorRole);
    }

    public void recordRemove(TimerTask before, TimerTask after, String reason,
                             String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_REMOVE, "揭麻完成", before, after, null, reason,
                operatorId, operatorName, operatorRole);
    }

    public void recordModify(TimerTask before, TimerTask after, String reason,
                             String operatorId, String operatorName, Integer operatorRole) {
        save(after, Constants.AUDIT_MODIFY, "参数修改", before, after, null, reason,
                operatorId, operatorName, operatorRole);
    }

    private void save(TimerTask task, Integer actionType, String actionName,
                      Object beforeObj, Object afterObj, Integer changeMinutes,
                      String reason, String operatorId, String operatorName, Integer operatorRole) {
        TaskAudit audit = new TaskAudit();
        audit.setTaskId(task.getId());
        audit.setStoreId(task.getStoreId());
        audit.setActionType(actionType);
        audit.setActionName(actionName);
        audit.setBeforeValue(toJson(beforeObj));
        audit.setAfterValue(toJson(afterObj));
        audit.setChangeMinutes(changeMinutes);
        audit.setReason(reason);
        audit.setOperatorId(operatorId);
        audit.setOperatorName(operatorName);
        audit.setOperatorRole(operatorRole);
        audit.setCreatedAt(LocalDateTime.now());
        try {
            auditMapper.insert(audit);
        } catch (Exception e) {
            log.error("记录审计日志失败 taskId={} actionType={}", task.getId(), actionType, e);
        }
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    public PageResult<TaskAudit> page(AuditQueryDTO q) {
        LambdaQueryWrapper<TaskAudit> w = new LambdaQueryWrapper<>();
        if (q.getTaskId() != null) w.eq(TaskAudit::getTaskId, q.getTaskId());
        if (q.getStoreId() != null) w.eq(TaskAudit::getStoreId, q.getStoreId());
        if (q.getActionType() != null && !q.getActionType().isEmpty()) w.in(TaskAudit::getActionType, q.getActionType());
        if (StrUtil.isNotBlank(q.getOperatorId())) w.eq(TaskAudit::getOperatorId, q.getOperatorId());
        if (q.getStartTime() != null) w.ge(TaskAudit::getCreatedAt, q.getStartTime());
        if (q.getEndTime() != null) w.le(TaskAudit::getCreatedAt, q.getEndTime());
        if (StrUtil.isNotBlank(q.getKeyword())) w.like(TaskAudit::getReason, q.getKeyword());
        w.orderByDesc(TaskAudit::getId);
        IPage<TaskAudit> page = auditMapper.selectPage(Page.of(q.getPageNum(), q.getPageSize()), w);
        return PageResult.of(page.getTotal(), q.getPageNum(), q.getPageSize(), page.getRecords());
    }

    public Map<String, Object> actionSummary() {
        Map<String, Object> m = new HashMap<>();
        m.put("create", Constants.AUDIT_CREATE);
        m.put("extend", Constants.AUDIT_EXTEND);
        m.put("pause", Constants.AUDIT_PAUSE);
        m.put("resume", Constants.AUDIT_RESUME);
        m.put("cancel", Constants.AUDIT_CANCEL);
        m.put("remove", Constants.AUDIT_REMOVE);
        m.put("modify", Constants.AUDIT_MODIFY);
        return m;
    }
}
