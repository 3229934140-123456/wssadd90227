package com.medcos.anesthesia.dto.store;

import com.medcos.anesthesia.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StoreQueryDTO extends PageQuery {
    private Integer status;
    private String province;
    private String city;
}
