package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_task_audit")
public class TaskAudit extends BaseEntity {
    private Long taskId;
    private Long storeId;
    private Integer actionType;
    private String actionName;
    private String beforeValue;
    private String afterValue;
    private Integer changeMinutes;
    private String reason;
    private String operatorId;
    private String operatorName;
    private Integer operatorRole;
}
