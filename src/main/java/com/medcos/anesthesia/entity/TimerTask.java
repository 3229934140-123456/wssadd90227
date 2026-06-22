package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_timer_task")
public class TimerTask extends BaseEntity {
    private String taskNo;
    private Integer sourceType;
    private String sourceRefNo;
    private Long storeId;
    private Long roomId;
    private Long projectRuleId;
    private String projectCode;
    private String projectName;
    private String patientName;
    private String patientPhone;
    private String patientTag;
    private String nurseId;
    private String nurseName;
    private String nurseWecom;
    private String doctorId;
    private String doctorName;
    private String doctorWecom;
    private Integer standardMinutes;
    private Integer preRemindMinutes;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime preRemindTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime maxSafeTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actualRemoveTime;

    private Integer taskStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pauseStartTime;

    private Integer totalPausedSeconds;
    private Integer extraMinutes;
    private Integer preReminded;
    private Integer dueNotified;
    private Integer timeoutNotified;
    private Integer escalateNotified;
    private Integer confirmCostSeconds;
    private String remark;
}
