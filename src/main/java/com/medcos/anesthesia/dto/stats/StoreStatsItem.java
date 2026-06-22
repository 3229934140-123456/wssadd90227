package com.medcos.anesthesia.dto.stats;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StoreStatsItem {
    private Long storeId;
    private String storeCode;
    private String storeName;
    private long taskCount;
    private long timeoutCount;
    private BigDecimal timeoutRate;
    private long notifyTotal;
    private long notifySuccess;
    private BigDecimal deliveryRate;
    private long avgConfirmSeconds;
    private long confirmSamples;
}
