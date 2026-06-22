package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_staff")
public class Staff extends BaseEntity {
    private Long storeId;
    private String staffNo;
    private String staffName;
    private Integer staffRole;
    private String wecomUserid;
    private String phone;
    private Integer status;
}
