package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notify_config")
public class NotifyConfig extends BaseEntity {
    private Long storeId;
    private Integer notifyType;
    private Integer targetRole;
    private String wecomWebhook;
    private String wecomUserIds;
    private String remark;
    private Integer enabled;
}
