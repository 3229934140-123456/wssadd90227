package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_project_rule")
public class ProjectRule extends BaseEntity {
    private String projectCode;
    private String projectName;
    private Integer standardMinutes;
    private Integer minRemoveMinutes;
    private Integer maxSafeMinutes;
    private Integer preRemindMinutes;
    private String description;
    private String applicableStores;
    private Integer status;
}
