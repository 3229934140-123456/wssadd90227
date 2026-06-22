package com.medcos.anesthesia.dto.store;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalTime;

@Data
public class StoreSaveDTO {
    private Long id;
    @NotBlank(message = "门店编码不能为空")
    private String storeCode;
    @NotBlank(message = "门店名称不能为空")
    private String storeName;
    private String province;
    private String city;
    private String address;
    @NotNull(message = "营业开始时间不能为空")
    private LocalTime businessStart;
    @NotNull(message = "营业结束时间不能为空")
    private LocalTime businessEnd;
    private String storeManager;
    private String storeManagerPhone;
    private String storeManagerWecom;
    private Integer status = 1;
}
