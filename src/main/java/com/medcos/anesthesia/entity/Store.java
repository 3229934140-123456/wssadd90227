package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_store")
public class Store extends BaseEntity {
    private String storeCode;
    private String storeName;
    private String province;
    private String city;
    private String address;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime businessStart;

    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime businessEnd;

    private String storeManager;
    private String storeManagerPhone;
    private String storeManagerWecom;
    private Integer status;
}
