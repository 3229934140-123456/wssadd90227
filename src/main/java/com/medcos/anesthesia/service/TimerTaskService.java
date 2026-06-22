package com.medcos.anesthesia.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medcos.anesthesia.common.BizException;
import com.medcos.anesthesia.common.Constants;
import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.dto.task.TaskActionDTO;
import com.medcos.anesthesia.dto.task.TaskCreateDTO;
import com.medcos.anesthesia.dto.task.TaskQueryDTO;
import com.medcos.anesthesia.entity.ProjectRule;
import com.medcos.anesthesia.entity.Staff;
import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.mapper.TimerTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimerTaskService {

    private final TimerTaskMapper taskMapper;
    private final ProjectRuleService projectRuleService;
    private final StoreService storeService;
    private final AuditService auditService;

    @Autowired
    @Lazy
    private NotifyDispatcherService notifyDispatcherService;

    @Transactional(rollbackFor = Exception.class)
    public TimerTask createTask(TaskCreateDTO dto) {
        ProjectRule rule = resolveRule(dto);
        if (dto.getCustomMinutes() != null && dto.getCustomMinutes() > 0) {
            if (dto.getCustomMinutes() < rule.getMinRemoveMinutes()) {
                throw new BizException("自定义敷麻分钟不能低于最短可揭麻时间 " + rule.getMinRemoveMinutes() + " 分钟");
            }
        }
        int standard = dto.getCustomMinutes() != null && dto.getCustomMinutes() > 0
                ? dto.getCustomMinutes() : rule.getStandardMinutes();
        int preMin = rule.getPreRemindMinutes() != null ? rule.getPreRemindMinutes() : 5;
        if (preMin >= standard) preMin = Math.max(1, standard / 5);

        fillStaffInfo(dto);

        TimerTask task = new TimerTask();
        task.setTaskNo(generateTaskNo());
        task.setSourceType(dto.getSourceType());
        task.setSourceRefNo(dto.getSourceRefNo());
        task.setStoreId(dto.getStoreId());
        task.setRoomId(dto.getRoomId());
        task.setProjectRuleId(rule.getId());
        task.setProjectCode(rule.getProjectCode());
        task.setProjectName(rule.getProjectName());
        task.setPatientName(dto.getPatientName());
        task.setPatientPhone(maskPhone(dto.getPatientPhone()));
        task.setPatientTag(dto.getPatientTag());
        task.setNurseId(dto.getNurseId());
        task.setNurseName(dto.getNurseName());
        task.setNurseWecom(dto.getNurseWecom());
        task.setDoctorId(dto.getDoctorId());
        task.setDoctorName(dto.getDoctorName());
        task.setDoctorWecom(dto.getDoctorWecom());
        task.setStandardMinutes(standard);
        task.setPreRemindMinutes(preMin);
        task.setApplyTime(dto.getApplyTime());
        task.setPreRemindTime(dto.getApplyTime().plusMinutes(standard - preMin));
        task.setDueTime(dto.getApplyTime().plusMinutes(standard));
        task.setMaxSafeTime(dto.getApplyTime().plusMinutes(rule.getMaxSafeMinutes()));
        task.setTaskStatus(Constants.TASK_STATUS_TIMING);
        task.setTotalPausedSeconds(0);
        task.setExtraMinutes(0);
        task.setPreReminded(0);
        task.setDueNotified(0);
        task.setTimeoutNotified(0);
        task.setEscalateNotified(0);
        task.setRemark(dto.getRemark());
        taskMapper.insert(task);

        String opId = dto.getOperatorId() != null ? dto.getOperatorId() : "SYSTEM";
        String opName = dto.getOperatorName() != null ? dto.getOperatorName() : "系统";
        Integer opRole = dto.getOperatorRole() != null ? dto.getOperatorRole() : Constants.ROLE_SYSTEM;
        auditService.recordCreate(task, opId, opName, opRole);

        notifyDispatcherService.onTaskCreated(task);
        return task;
    }

    private ProjectRule resolveRule(TaskCreateDTO dto) {
        ProjectRule rule;
        if (dto.getProjectRuleId() != null) {
            rule = projectRuleService.get(dto.getProjectRuleId());
            if (rule == null) throw new BizException("项目规则不存在");
        } else {
            rule = projectRuleService.getByCode(dto.getProjectCode());
            if (rule == null) throw new BizException("项目编码未配置规则: " + dto.getProjectCode());
        }
        if (!projectRuleService.isApplicableTo(rule, dto.getStoreId())) {
            throw new BizException("该项目规则不适用于指定门店");
        }
        return rule;
    }

    private void fillStaffInfo(TaskCreateDTO dto) {
        if (StrUtil.isNotBlank(dto.getNurseId()) && StrUtil.isBlank(dto.getNurseWecom())) {
            Staff s = storeService.getStaffByNo(dto.getNurseId());
            if (s != null) {
                if (StrUtil.isBlank(dto.getNurseName())) dto.setNurseName(s.getStaffName());
                dto.setNurseWecom(s.getWecomUserid());
            }
        }
        if (StrUtil.isNotBlank(dto.getDoctorId()) && StrUtil.isBlank(dto.getDoctorWecom())) {
            Staff s = storeService.getStaffByNo(dto.getDoctorId());
            if (s != null) {
                if (StrUtil.isBlank(dto.getDoctorName())) dto.setDoctorName(s.getStaffName());
                dto.setDoctorWecom(s.getWecomUserid());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public TimerTask extendTime(TaskActionDTO dto) {
        if (dto.getExtraMinutes() == null || dto.getExtraMinutes() < 1) {
            throw new BizException("加时分钟数必须大于0");
        }
        TimerTask before = getRequired(dto.getTaskId());
        if (before.getTaskStatus() != Constants.TASK_STATUS_TIMING
                && before.getTaskStatus() != Constants.TASK_STATUS_TIMEOUT) {
            throw new BizException("当前任务状态不允许加时");
        }
        TimerTask after = copy(before);
        int add = dto.getExtraMinutes();
        int pauseSeconds = before.getTotalPausedSeconds() != null ? before.getTotalPausedSeconds() : 0;
        LocalDateTime baseApply = before.getApplyTime().plusSeconds(pauseSeconds);
        after.setExtraMinutes((before.getExtraMinutes() != null ? before.getExtraMinutes() : 0) + add);
        int newTotal = before.getStandardMinutes() + after.getExtraMinutes();
        after.setPreRemindTime(baseApply.plusMinutes(newTotal - before.getPreRemindMinutes()));
        after.setDueTime(baseApply.plusMinutes(newTotal));
        after.setMaxSafeTime(baseApply.plusMinutes(newTotal + 30));
        if (after.getPreRemindTime().isAfter(LocalDateTime.now())) {
            after.setPreReminded(0);
        }
        after.setDueNotified(0);
        after.setTimeoutNotified(0);
        after.setEscalateNotified(0);
        after.setTaskStatus(Constants.TASK_STATUS_TIMING);
        taskMapper.updateById(after);

        auditService.recordExtend(before, after, add, dto.getReason(),
                dto.getOperatorId(), dto.getOperatorName(), dto.getOperatorRole());
        return after;
    }

    @Transactional(rollbackFor = Exception.class)
    public TimerTask pause(TaskActionDTO dto) {
        TimerTask before = getRequired(dto.getTaskId());
        if (before.getTaskStatus() != Constants.TASK_STATUS_TIMING
                && before.getTaskStatus() != Constants.TASK_STATUS_TIMEOUT) {
            throw new BizException("当前任务状态不允许暂停");
        }
        TimerTask after = copy(before);
        after.setTaskStatus(Constants.TASK_STATUS_PAUSED);
        after.setPauseStartTime(LocalDateTime.now());
        taskMapper.updateById(after);
        auditService.recordPause(before, after, dto.getReason(),
                dto.getOperatorId(), dto.getOperatorName(), dto.getOperatorRole());
        return after;
    }

    @Transactional(rollbackFor = Exception.class)
    public TimerTask resume(TaskActionDTO dto) {
        TimerTask before = getRequired(dto.getTaskId());
        if (before.getTaskStatus() != Constants.TASK_STATUS_PAUSED) {
            throw new BizException("任务未处于暂停状态");
        }
        LocalDateTime now = LocalDateTime.now();
        TimerTask after = copy(before);
        if (before.getPauseStartTime() != null) {
            int paused = (int) Duration.between(before.getPauseStartTime(), now).getSeconds();
            after.setTotalPausedSeconds(
                    (before.getTotalPausedSeconds() != null ? before.getTotalPausedSeconds() : 0) + paused);
        }
        int pauseSeconds = after.getTotalPausedSeconds();
        LocalDateTime baseApply = before.getApplyTime().plusSeconds(pauseSeconds);
        int total = before.getStandardMinutes() + (before.getExtraMinutes() != null ? before.getExtraMinutes() : 0);
        after.setPreRemindTime(baseApply.plusMinutes(total - before.getPreRemindMinutes()));
        after.setDueTime(baseApply.plusMinutes(total));
        after.setMaxSafeTime(baseApply.plusMinutes(total + 30));
        after.setPauseStartTime(null);
        after.setTaskStatus(Constants.TASK_STATUS_TIMING);
        after.setPreReminded(after.getPreRemindTime().isAfter(now) ? 0 : 1);
        after.setDueNotified(after.getDueTime().isAfter(now) ? 0 : 1);
        taskMapper.updateById(after);
        auditService.recordResume(before, after, dto.getReason(),
                dto.getOperatorId(), dto.getOperatorName(), dto.getOperatorRole());
        return after;
    }

    @Transactional(rollbackFor = Exception.class)
    public TimerTask cancel(TaskActionDTO dto) {
        TimerTask before = getRequired(dto.getTaskId());
        if (before.getTaskStatus() == Constants.TASK_STATUS_REMOVED
                || before.getTaskStatus() == Constants.TASK_STATUS_CANCELLED) {
            throw new BizException("任务已结束，不能取消");
        }
        TimerTask after = copy(before);
        after.setTaskStatus(Constants.TASK_STATUS_CANCELLED);
        taskMapper.updateById(after);
        auditService.recordCancel(before, after, dto.getReason(),
                dto.getOperatorId(), dto.getOperatorName(), dto.getOperatorRole());
        return after;
    }

    @Transactional(rollbackFor = Exception.class)
    public TimerTask removeAnesthesia(TaskActionDTO dto) {
        TimerTask before = getRequired(dto.getTaskId());
        if (before.getTaskStatus() != Constants.TASK_STATUS_TIMING
                && before.getTaskStatus() != Constants.TASK_STATUS_TIMEOUT
                && before.getTaskStatus() != Constants.TASK_STATUS_PAUSED) {
            throw new BizException("当前任务状态不能揭麻");
        }
        ProjectRule rule = projectRuleService.get(before.getProjectRuleId());
        LocalDateTime now = LocalDateTime.now();
        int pauseSeconds = before.getTotalPausedSeconds() != null ? before.getTotalPausedSeconds() : 0;
        long actualMinutes = Duration.between(before.getApplyTime().plusSeconds(pauseSeconds), now).toMinutes();
        if (rule != null && actualMinutes < rule.getMinRemoveMinutes()) {
            throw new BizException("敷麻时长不足最短可揭麻时间(" + rule.getMinRemoveMinutes() + "分钟)，当前已敷" + actualMinutes + "分钟。如需强制揭麻，请先联系店长确认并修改规则。");
        }
        TimerTask after = copy(before);
        after.setActualRemoveTime(now);
        after.setTaskStatus(Constants.TASK_STATUS_REMOVED);
        if (before.getPauseStartTime() != null) {
            int paused = (int) Duration.between(before.getPauseStartTime(), now).getSeconds();
            after.setTotalPausedSeconds(pauseSeconds + paused);
            after.setPauseStartTime(null);
        }
        if (before.getDueNotified() != null && before.getDueNotified() == 1) {
            int cost = (int) Duration.between(before.getDueTime(), now).getSeconds();
            after.setConfirmCostSeconds(cost);
        }
        taskMapper.updateById(after);
        String reason = StrUtil.isNotBlank(dto.getReason()) ? dto.getReason() : "正常揭麻";
        auditService.recordRemove(before, after, reason,
                dto.getOperatorId(), dto.getOperatorName(), dto.getOperatorRole());
        return after;
    }

    public TimerTask getRequired(Long id) {
        TimerTask t = taskMapper.selectById(id);
        if (t == null) throw new BizException("任务不存在");
        return t;
    }

    public TimerTask get(Long id) {
        return getRequired(id);
    }

    public TimerTask getByTaskNo(String taskNo) {
        return taskMapper.selectOne(new LambdaQueryWrapper<TimerTask>()
                .eq(TimerTask::getTaskNo, taskNo).last("LIMIT 1"));
    }

    public PageResult<TimerTask> page(TaskQueryDTO q) {
        LambdaQueryWrapper<TimerTask> w = new LambdaQueryWrapper<>();
        if (q.getStoreId() != null) w.eq(TimerTask::getStoreId, q.getStoreId());
        if (q.getRoomId() != null) w.eq(TimerTask::getRoomId, q.getRoomId());
        if (q.getTaskStatus() != null && !q.getTaskStatus().isEmpty()) w.in(TimerTask::getTaskStatus, q.getTaskStatus());
        if (q.getSourceType() != null) w.eq(TimerTask::getSourceType, q.getSourceType());
        if (StrUtil.isNotBlank(q.getTaskNo())) w.eq(TimerTask::getTaskNo, q.getTaskNo());
        if (StrUtil.isNotBlank(q.getPatientName())) w.like(TimerTask::getPatientName, q.getPatientName());
        if (StrUtil.isNotBlank(q.getNurseName())) w.like(TimerTask::getNurseName, q.getNurseName());
        if (q.getApplyTimeStart() != null) w.ge(TimerTask::getApplyTime, q.getApplyTimeStart());
        if (q.getApplyTimeEnd() != null) w.le(TimerTask::getApplyTime, q.getApplyTimeEnd());
        w.orderByDesc(TimerTask::getId);
        IPage<TimerTask> page = taskMapper.selectPage(Page.of(q.getPageNum(), q.getPageSize()), w);
        return PageResult.of(page.getTotal(), q.getPageNum(), q.getPageSize(), page.getRecords());
    }

    public List<TimerTask> listActiveForScan(int limit) {
        List<Map<String, Object>> ids = taskMapper.listActiveTasksSimple(limit);
        if (ids.isEmpty()) return new ArrayList<>();
        List<Long> idList = ids.stream().map(m -> ((Number) m.get("id")).longValue()).toList();
        return taskMapper.selectBatchIds(idList);
    }

    public void updateFlags(TimerTask task) {
        taskMapper.updateById(task);
    }

    private TimerTask copy(TimerTask src) {
        TimerTask t = new TimerTask();
        org.springframework.beans.BeanUtils.copyProperties(src, t);
        return t;
    }

    private String generateTaskNo() {
        return "AT" + IdUtil.getSnowflakeNextIdStr();
    }

    private String maskPhone(String phone) {
        if (StrUtil.isBlank(phone)) return phone;
        if (phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
