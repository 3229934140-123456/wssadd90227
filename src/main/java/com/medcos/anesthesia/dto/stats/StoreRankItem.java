package com.medcos.anesthesia.dto.stats;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StoreRankItem {
    private Long storeId;
    private String storeCode;
    private String storeName;
    private long count;
    private BigDecimal rate;
    private long avgSeconds;
}
