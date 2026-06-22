package com.medcos.anesthesia.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medcos.anesthesia.common.Constants;
import com.medcos.anesthesia.dto.stats.*;
import com.medcos.anesthesia.entity.NotifyRecord;
import com.medcos.anesthesia.entity.Store;
import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.mapper.NotifyRecordMapper;
import com.medcos.anesthesia.mapper.TimerTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final TimerTaskMapper taskMapper;
    private final NotifyRecordMapper recordMapper;
    private final StoreService storeService;

    public DashboardStats dashboard(StatsQueryDTO q) {
        LocalDateTime start = q.getStartTime() != null ? q.getStartTime()
                : LocalDateTime.now().minusDays(30).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = q.getEndTime() != null ? q.getEndTime() : LocalDateTime.now();
        int topN = q.getTopN() != null ? q.getTopN() : 10;

        DashboardStats stats = new DashboardStats();

        List<TimerTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<TimerTask>()
                .ge(TimerTask::getApplyTime, start)
                .le(TimerTask::getApplyTime, end)
                .eq(q.getStoreId() != null, TimerTask::getStoreId, q.getStoreId()));

        stats.setTotalTasks(tasks.size());
        long timeoutCnt = tasks.stream().filter(t -> Objects.equals(t.getTaskStatus(), Constants.TASK_STATUS_TIMEOUT)).count();
        stats.setTimeoutCount(timeoutCnt);

        List<NotifyRecord> records = recordMapper.selectList(new LambdaQueryWrapper<NotifyRecord>()
                .ge(NotifyRecord::getCreatedAt, start)
                .le(NotifyRecord::getCreatedAt, end)
                .eq(q.getStoreId() != null, NotifyRecord::getStoreId, q.getStoreId()));
        stats.setTotalNotifies(records.size());
        long succ = records.stream().filter(r -> Objects.equals(r.getStatus(), 1)).count();
        stats.setSuccessNotifies(succ);

        List<Integer> confirms = tasks.stream()
                .filter(t -> t.getConfirmCostSeconds() != null && t.getConfirmCostSeconds() > 0)
                .map(TimerTask::getConfirmCostSeconds)
                .toList();
        stats.setConfirmSamples(confirms.size());
        if (!confirms.isEmpty()) {
            long avg = (long) confirms.stream().mapToInt(Integer::intValue).average().orElse(0);
            stats.setAvgConfirmSeconds(avg);
        }

        stats.computeRates();

        Map<Long, List<TimerTask>> taskByStore = tasks.stream()
                .collect(Collectors.groupingBy(TimerTask::getStoreId));
        Map<Long, List<NotifyRecord>> recByStore = records.stream()
                .collect(Collectors.groupingBy(NotifyRecord::getStoreId));

        Map<Long, Store> storeMap = new HashMap<>();
        for (Store s : storeService.listAllEnabled()) storeMap.put(s.getId(), s);
        storeMap.putAll(loadStores(taskByStore.keySet()));

        List<StoreStatsItem> storeList = new ArrayList<>();
        Set<Long> allStoreIds = new HashSet<>();
        allStoreIds.addAll(taskByStore.keySet());
        allStoreIds.addAll(recByStore.keySet());

        for (Long sid : allStoreIds) {
            StoreStatsItem item = new StoreStatsItem();
            Store s = storeMap.get(sid);
            item.setStoreId(sid);
            if (s != null) {
                item.setStoreCode(s.getStoreCode());
                item.setStoreName(s.getStoreName());
            } else {
                item.setStoreCode("STORE-" + sid);
                item.setStoreName("门店" + sid);
            }
            List<TimerTask> st = taskByStore.getOrDefault(sid, Collections.emptyList());
            List<NotifyRecord> sr = recByStore.getOrDefault(sid, Collections.emptyList());
            item.setTaskCount(st.size());
            long stT = st.stream().filter(t -> Objects.equals(t.getTaskStatus(), Constants.TASK_STATUS_TIMEOUT)).count();
            item.setTimeoutCount(stT);
            item.setTimeoutRate(pct(stT, st.size()));
            item.setNotifyTotal(sr.size());
            long sSucc = sr.stream().filter(r -> Objects.equals(r.getStatus(), 1)).count();
            item.setNotifySuccess(sSucc);
            item.setDeliveryRate(pct(sSucc, sr.size()));
            List<Integer> sc = st.stream()
                    .filter(t -> t.getConfirmCostSeconds() != null && t.getConfirmCostSeconds() > 0)
                    .map(TimerTask::getConfirmCostSeconds).toList();
            item.setConfirmSamples(sc.size());
            if (!sc.isEmpty()) {
                item.setAvgConfirmSeconds((long) sc.stream().mapToInt(Integer::intValue).average().orElse(0));
            }
            storeList.add(item);
        }

        stats.setStoreList(storeList);

        List<StoreRankItem> timeoutRank = storeList.stream()
                .filter(i -> i.getTaskCount() > 0)
                .sorted((a, b) -> {
                    int r = b.getTimeoutRate().compareTo(a.getTimeoutRate());
                    if (r != 0) return r;
                    return Long.compare(b.getTimeoutCount(), a.getTimeoutCount());
                })
                .limit(topN)
                .map(i -> toRankItem(i, 1))
                .toList();
        stats.setTimeoutRanking(timeoutRank);

        List<StoreRankItem> slowRank = storeList.stream()
                .filter(i -> i.getConfirmSamples() > 0)
                .sorted((a, b) -> Long.compare(b.getAvgConfirmSeconds(), a.getAvgConfirmSeconds()))
                .limit(topN)
                .map(i -> toRankItem(i, 2))
                .toList();
        stats.setSlowConfirmRanking(slowRank);

        List<StoreRankItem> lowDelivRank = storeList.stream()
                .filter(i -> i.getNotifyTotal() > 0)
                .sorted(Comparator.comparing(StoreStatsItem::getDeliveryRate))
                .limit(topN)
                .map(i -> toRankItem(i, 3))
                .toList();
        stats.setLowDeliveryRanking(lowDelivRank);

        return stats;
    }

    private Map<Long, Store> loadStores(Set<Long> ids) {
        Map<Long, Store> m = new HashMap<>();
        if (ids == null || ids.isEmpty()) return m;
        List<Store> all = storeService.listAllEnabled();
        for (Store s : all) m.put(s.getId(), s);
        return m;
    }

    private StoreRankItem toRankItem(StoreStatsItem s, int type) {
        StoreRankItem r = new StoreRankItem();
        r.setStoreId(s.getStoreId());
        r.setStoreCode(s.getStoreCode());
        r.setStoreName(s.getStoreName());
        if (type == 1) {
            r.setCount(s.getTimeoutCount());
            r.setRate(s.getTimeoutRate());
        } else if (type == 2) {
            r.setAvgSeconds(s.getAvgConfirmSeconds());
            r.setCount(s.getConfirmSamples());
        } else {
            r.setRate(s.getDeliveryRate());
            r.setCount(s.getNotifySuccess());
        }
        return r;
    }

    private BigDecimal pct(long a, long b) {
        if (b == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(a).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(b), 2, RoundingMode.HALF_UP);
    }
}
