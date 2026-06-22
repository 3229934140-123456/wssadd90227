package com.medcos.anesthesia.dto.project;

import com.medcos.anesthesia.common.PageQuery;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProjectRuleSaveDTO {
    private Long id;
    @NotBlank(message = "项目编码不能为空")
    private String projectCode;
    @NotBlank(message = "项目名称不能为空")
    private String projectName;
    @NotNull(message = "标准敷麻分钟不能为空")
    @Min(value = 1, message = "标准敷麻分钟至少1分钟")
    private Integer standardMinutes;
    @NotNull(message = "最短可揭麻分钟不能为空")
    @Min(value = 1, message = "最短可揭麻分钟至少1分钟")
    private Integer minRemoveMinutes;
    @NotNull(message = "最长安全提醒分钟不能为空")
    @Min(value = 1, message = "最长安全提醒分钟至少1分钟")
    private Integer maxSafeMinutes;
    private Integer preRemindMinutes = 5;
    private String description;
    private String applicableStores;
    private Integer status = 1;
}
