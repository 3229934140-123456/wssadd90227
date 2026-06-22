package com.medcos.anesthesia.common;

import jakarta.validation.constraints.Min;
import lombok.Data;
import java.io.Serializable;

@Data
public class PageQuery implements Serializable {
    @Min(value = 1, message = "页码最小为1")
    private Long pageNum = 1L;

    @Min(value = 1, message = "每页条数最小为1")
    private Long pageSize = 20L;

    private String keyword;
}
