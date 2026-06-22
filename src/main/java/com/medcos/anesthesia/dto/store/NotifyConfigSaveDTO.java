package com.medcos.anesthesia.dto.store;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotifyConfigSaveDTO {
    private Long id;
    @NotNull(message = "门店ID不能为空")
    private Long storeId;
    @NotNull(message = "通知类型不能为空")
    private Integer notifyType;
    @NotNull(message = "接收角色不能为空")
    private Integer targetRole;
    private String wecomWebhook;
    private String wecomUserIds;
    private String remark;
    private Integer enabled = 1;
}
