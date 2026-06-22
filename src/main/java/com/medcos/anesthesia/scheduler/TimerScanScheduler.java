package com.medcos.anesthesia.scheduler;

import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.service.NotifyDispatcherService;
import com.medcos.anesthesia.service.TimerTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimerScanScheduler {

    private final TimerTaskService timerTaskService;
    private final NotifyDispatcherService dispatcherService;

    @Value("${app.timer.scan-interval-seconds:30}")
    private int scanInterval;

    @Scheduled(fixedDelayString = "${app.timer.scan-interval-seconds:30}000")
    public void scan() {
        try {
            int limit = 500;
            int totalProcessed = 0;
            while (true) {
                List<TimerTask> tasks = timerTaskService.listActiveForScan(limit);
                if (tasks.isEmpty()) break;
                for (TimerTask task : tasks) {
                    try {
                        dispatcherService.processTick(task);
                        timerTaskService.updateFlags(task);
                    } catch (Exception e) {
                        log.error("处理任务调度异常 taskId={}", task.getId(), e);
                    }
                }
                totalProcessed += tasks.size();
                if (tasks.size() < limit) break;
            }
            if (totalProcessed > 0) {
                log.debug("本轮扫描处理任务数: {}", totalProcessed);
            }
        } catch (Exception e) {
            log.error("定时扫描异常", e);
        }
    }
}
