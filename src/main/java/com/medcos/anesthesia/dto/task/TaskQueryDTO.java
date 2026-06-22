package com.medcos.anesthesia.dto.task;

import com.medcos.anesthesia.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class TaskQueryDTO extends PageQuery {
    private Long storeId;
    private Long roomId;
    private List<Integer> taskStatus;
    private Integer sourceType;
    private String patientName;
    private String nurseName;
    private String taskNo;
    private LocalDateTime applyTimeStart;
    private LocalDateTime applyTimeEnd;
}
