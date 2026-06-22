package com.medcos.anesthesia.common;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {
    private Long total;
    private Long pageNum;
    private Long pageSize;
    private List<T> rows;

    public static <T> PageResult<T> of(Long total, Long pageNum, Long pageSize, List<T> rows) {
        PageResult<T> pr = new PageResult<>();
        pr.setTotal(total);
        pr.setPageNum(pageNum);
        pr.setPageSize(pageSize);
        pr.setRows(rows);
        return pr;
    }
}
