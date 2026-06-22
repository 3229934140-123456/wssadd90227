package com.medcos.anesthesia.dto.task;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskActionDTO {
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    @NotNull(message = "操作人账号不能为空")
    private String operatorId;
    @NotNull(message = "操作人姓名不能为空")
    private String operatorName;
    @NotNull(message = "操作人角色不能为空")
    private Integer operatorRole;
    @NotBlank(message = "操作原因不能为空")
    private String reason;
    @Min(value = 1, message = "加时分钟至少1分钟")
    private Integer extraMinutes;
}
