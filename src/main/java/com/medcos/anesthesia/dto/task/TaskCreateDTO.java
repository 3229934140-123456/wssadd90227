package com.medcos.anesthesia.dto.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TaskCreateDTO {
    @NotNull(message = "来源类型不能为空")
    private Integer sourceType;
    private String sourceRefNo;
    @NotNull(message = "门店ID不能为空")
    private Long storeId;
    private Long roomId;
    private Long projectRuleId;
    @NotBlank(message = "项目编码不能为空")
    private String projectCode;
    @NotBlank(message = "顾客姓名不能为空")
    private String patientName;
    private String patientPhone;
    private String patientTag;
    private String nurseId;
    private String nurseName;
    private String nurseWecom;
    private String doctorId;
    private String doctorName;
    private String doctorWecom;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "敷贴开始时间不能为空")
    private LocalDateTime applyTime;
    private Integer customMinutes;
    private String remark;
    private String operatorId;
    private String operatorName;
    private Integer operatorRole;
}
