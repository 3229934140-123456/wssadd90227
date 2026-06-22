package com.medcos.anesthesia.dto.task;

import com.medcos.anesthesia.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AuditQueryDTO extends PageQuery {
    private Long taskId;
    private Long storeId;
    private List<Integer> actionType;
    private String operatorId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
