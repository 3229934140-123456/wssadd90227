package com.medcos.anesthesia.dto.stats;

import lombok.Data;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Data
public class DashboardStats {
    private long totalTasks;
    private long timeoutCount;
    private BigDecimal timeoutRate;
    private BigDecimal deliveryRate;
    private long totalNotifies;
    private long successNotifies;
    private BigDecimal avgConfirmSeconds;
    private long confirmSamples;
    private List<StoreRankItem> timeoutRanking;
    private List<StoreRankItem> slowConfirmRanking;
    private List<StoreRankItem> lowDeliveryRanking;
    private List<StoreStatsItem> storeList;

    public void computeRates() {
        if (totalTasks > 0) {
            timeoutRate = pct(timeoutCount, totalTasks);
        }
        if (totalNotifies > 0) {
            deliveryRate = pct(successNotifies, totalNotifies);
        }
    }

    private BigDecimal pct(long a, long b) {
        if (b == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(a).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(b), 2, RoundingMode.HALF_UP);
    }
}
