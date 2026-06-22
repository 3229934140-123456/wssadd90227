package com.medcos.anesthesia.dto.store;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StaffSaveDTO {
    private Long id;
    @NotNull(message = "门店ID不能为空")
    private Long storeId;
    @NotBlank(message = "员工工号不能为空")
    private String staffNo;
    @NotBlank(message = "员工姓名不能为空")
    private String staffName;
    @NotNull(message = "员工角色不能为空")
    private Integer staffRole;
    private String wecomUserid;
    private String phone;
    private Integer status = 1;
}
