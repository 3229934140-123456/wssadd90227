package com.medcos.anesthesia.dto.stats;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StatsQueryDTO {
    private Long storeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer topN = 10;
}
