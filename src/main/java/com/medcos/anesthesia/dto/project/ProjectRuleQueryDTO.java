package com.medcos.anesthesia.dto.project;

import com.medcos.anesthesia.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectRuleQueryDTO extends PageQuery {
    private Integer status;
    private Long storeId;
}
