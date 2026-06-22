package com.medcos.anesthesia.service;

import cn.hutool.core.util.StrUtil;
import com.medcos.anesthesia.common.Constants;
import com.medcos.anesthesia.entity.NotifyConfig;
import com.medcos.anesthesia.entity.NotifyRecord;
import com.medcos.anesthesia.entity.Store;
import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.integration.WecomClient;
import com.medcos.anesthesia.mapper.NotifyRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotifyDispatcherService {

    private final NotifyRecordMapper recordMapper;
    private final StoreService storeService;
    private final WecomClient wecomClient;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    @Async
    public void onTaskCreated(TimerTask task) {
        log.info("任务创建成功: taskNo={} storeId={}", task.getTaskNo(), task.getStoreId());
    }

    public void processTick(TimerTask task) {
        LocalDateTime now = LocalDateTime.now();
        int status = task.getTaskStatus() != null ? task.getTaskStatus() : 0;
        if (status != Constants.TASK_STATUS_TIMING && status != Constants.TASK_STATUS_TIMEOUT) {
            return;
        }
        if (task.getPreReminded() == null || task.getPreReminded() == 0) {
            if (task.getPreRemindTime() != null && !now.isBefore(task.getPreRemindTime())) {
                dispatch(task, Constants.NOTIFY_PRE);
                task.setPreReminded(1);
            }
        }
        if (task.getDueNotified() == null || task.getDueNotified() == 0) {
            if (task.getDueTime() != null && !now.isBefore(task.getDueTime())) {
                dispatch(task, Constants.NOTIFY_DUE);
                task.setDueNotified(1);
            }
        }
        if (task.getMaxSafeTime() != null && !now.isBefore(task.getMaxSafeTime())) {
            if (task.getTimeoutNotified() == null || task.getTimeoutNotified() == 0) {
                dispatch(task, Constants.NOTIFY_TIMEOUT);
                task.setTimeoutNotified(1);
                task.setTaskStatus(Constants.TASK_STATUS_TIMEOUT);
            }
            Duration d = Duration.between(task.getMaxSafeTime(), now);
            if (d.toMinutes() >= 30 && (task.getEscalateNotified() == null || task.getEscalateNotified() == 0)) {
                dispatch(task, Constants.NOTIFY_ESCALATE);
                task.setEscalateNotified(1);
            }
        }
    }

    @Async
    public void dispatch(TimerTask task, int notifyType) {
        try {
            Store store = storeService.getStore(task.getStoreId());
            String storeName = store != null ? store.getStoreName() : ("门店-" + task.getStoreId());
            String title = buildTitle(notifyType);
            String content = buildContent(title, task, storeName, notifyType);
            String md = buildMarkdown(title, task, storeName, notifyType);

            List<NotifyConfig> configs = storeService.listNotifyConfigByStore(task.getStoreId(), null);
            configs.stream()
                    .filter(c -> c.getNotifyType() != null && c.getNotifyType() == notifyType)
                    .forEach(cfg -> {
                        NotifyRecord record = buildRecord(task, cfg, notifyType, content);
                        try {
                            recordMapper.insert(record);
                            boolean ok;
                            if (cfg.getTargetRole() != null && cfg.getTargetRole() == Constants.ROLE_WECOM_GROUP) {
                                ok = wecomClient.sendWebhook(cfg.getWecomWebhook(), md);
                            } else {
                                ok = dispatchByRole(task, cfg, md, notifyType, store);
                            }
                            record.setStatus(ok ? 1 : 2);
                            record.setSendTime(LocalDateTime.now());
                            if (!ok) record.setErrorMsg("企业微信接口返回失败");
                            recordMapper.updateById(record);
                        } catch (Exception e) {
                            log.error("发送通知失败 taskId={} role={}", task.getId(), cfg.getTargetRole(), e);
                            try {
                                record.setStatus(2);
                                record.setErrorMsg(e.getMessage() != null ? e.getMessage().substring(0, 500) : "异常");
                                recordMapper.updateById(record);
                            } catch (Exception ignored) {}
                        }
                    });
        } catch (Exception e) {
            log.error("调度通知异常 taskId={} notifyType={}", task.getId(), notifyType, e);
        }
    }

    private boolean dispatchByRole(TimerTask task, NotifyConfig cfg, String markdown, int notifyType, Store store) {
        StringBuilder receivers = new StringBuilder();
        if (cfg.getTargetRole() != null) {
            switch (cfg.getTargetRole()) {
                case Constants.ROLE_NURSE -> append(receivers, task.getNurseWecom());
                case Constants.ROLE_DOCTOR -> append(receivers, task.getDoctorWecom());
                case Constants.ROLE_MANAGER -> append(receivers, store != null ? store.getStoreManagerWecom() : null);
                default -> {}
            }
        }
        if (StrUtil.isNotBlank(cfg.getWecomUserIds())) {
            if (!receivers.isEmpty()) receivers.append("|");
            receivers.append(cfg.getWecomUserIds().replace(",", "|"));
        }
        if (receivers.isEmpty()) {
            receivers.append("@all");
        }
        return wecomClient.sendMarkdownToUsers(receivers.toString(), markdown);
    }

    private NotifyRecord buildRecord(TimerTask task, NotifyConfig cfg, int notifyType, String content) {
        NotifyRecord r = new NotifyRecord();
        r.setTaskId(task.getId());
        r.setStoreId(task.getStoreId());
        r.setNotifyType(notifyType);
        r.setTargetRole(cfg.getTargetRole());
        r.setChannel(Constants.CHANNEL_WECOM);
        r.setWecomWebhook(cfg.getWecomWebhook());
        if (cfg.getTargetRole() != null) {
            switch (cfg.getTargetRole()) {
                case Constants.ROLE_NURSE -> r.setReceiver(task.getNurseName());
                case Constants.ROLE_DOCTOR -> r.setReceiver(task.getDoctorName());
                case Constants.ROLE_MANAGER -> r.setReceiver("店长");
                case Constants.ROLE_WECOM_GROUP -> r.setReceiver("企业微信群");
                default -> {}
            }
        }
        r.setContent(content);
        r.setStatus(0);
        r.setDeliveryAck(0);
        return r;
    }

    private String buildTitle(int notifyType) {
        return switch (notifyType) {
            case Constants.NOTIFY_PRE -> "[预提醒] 即将到揭麻时间";
            case Constants.NOTIFY_DUE -> "[到点提醒] 麻药敷贴时间已到";
            case Constants.NOTIFY_TIMEOUT -> "[超时告警] 已超过最长安全时间，请注意！";
            case Constants.NOTIFY_ESCALATE -> "[升级告警] 超时超过30分钟，店长请立即处理！";
            default -> "[麻药敷贴提醒]";
        };
    }

    private String buildContent(String title, TimerTask task, String storeName, int notifyType) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append("\n门店: ").append(storeName);
        sb.append("\n项目: ").append(task.getProjectName());
        sb.append("\n顾客: ").append(task.getPatientName());
        if (StrUtil.isNotBlank(task.getPatientTag())) sb.append(" (").append(task.getPatientTag()).append(")");
        sb.append("\n敷贴开始: ").append(task.getApplyTime().format(FMT));
        sb.append("\n标准到点: ").append(task.getDueTime().format(FMT));
        sb.append("\n护士: ").append(nvl(task.getNurseName(), "未指定"));
        sb.append("\n医生: ").append(nvl(task.getDoctorName(), "未指定"));
        return sb.toString();
    }

    private String buildMarkdown(String title, TimerTask task, String storeName, int notifyType) {
        StringBuilder sb = new StringBuilder();
        String emoji = switch (notifyType) {
            case Constants.NOTIFY_PRE -> "⏰";
            case Constants.NOTIFY_DUE -> "✅";
            case Constants.NOTIFY_TIMEOUT -> "⚠️";
            case Constants.NOTIFY_ESCALATE -> "🚨";
            default -> "💡";
        };
        sb.append(emoji).append(" **").append(title).append("**\n");
        sb.append("> **门店**：").append(storeName).append("\n");
        sb.append("> **项目**：").append(task.getProjectName()).append("\n");
        sb.append("> **顾客**：").append(task.getPatientName());
        if (StrUtil.isNotBlank(task.getPatientTag())) sb.append("(").append(task.getPatientTag()).append(")");
        sb.append("\n");
        sb.append("> **敷贴开始**：").append(task.getApplyTime().format(FMT)).append("\n");
        sb.append("> **标准到点**：").append(task.getDueTime().format(FMT)).append("\n");
        sb.append("> **最长安全**：").append(task.getMaxSafeTime().format(FMT)).append("\n");
        sb.append("> **执行护士**：<@").append(nvl(task.getNurseWecom(), task.getNurseName(), "未指定")).append(">\n");
        sb.append("> **治疗医生**：<@").append(nvl(task.getDoctorWecom(), task.getDoctorName(), "未指定")).append(">\n");
        sb.append("> **任务编号**：").append(task.getTaskNo()).append("\n");
        if (notifyType == Constants.NOTIFY_TIMEOUT || notifyType == Constants.NOTIFY_ESCALATE) {
            LocalDateTime ref = notifyType == Constants.NOTIFY_ESCALATE ? task.getMaxSafeTime() : task.getMaxSafeTime();
            long mins = Duration.between(ref, LocalDateTime.now()).toMinutes();
            sb.append("> **已超时**：").append(mins).append(" 分钟\n");
        }
        return sb.toString();
    }

    private void append(StringBuilder sb, String s) {
        if (StrUtil.isBlank(s)) return;
        if (!sb.isEmpty()) sb.append("|");
        sb.append(s);
    }

    private String nvl(String s, String d) {
        return StrUtil.isNotBlank(s) ? s : d;
    }

    private String nvl(String a, String b, String d) {
        if (StrUtil.isNotBlank(a)) return a;
        if (StrUtil.isNotBlank(b)) return b;
        return d;
    }
}
