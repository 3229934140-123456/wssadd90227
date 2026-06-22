package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notify_record")
public class NotifyRecord extends BaseEntity {
    private Long taskId;
    private Long storeId;
    private Integer notifyType;
    private Integer targetRole;
    private Integer channel;
    private String wecomWebhook;
    private String receiver;
    private String content;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    private String errorMsg;
    private Integer deliveryAck;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ackTime;
}
