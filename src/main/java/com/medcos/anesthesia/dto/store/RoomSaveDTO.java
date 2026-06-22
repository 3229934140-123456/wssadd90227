package com.medcos.anesthesia.dto.store;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoomSaveDTO {
    private Long id;
    @NotNull(message = "门店ID不能为空")
    private Long storeId;
    @NotBlank(message = "治疗室编号不能为空")
    private String roomCode;
    @NotBlank(message = "治疗室名称不能为空")
    private String roomName;
    private String floor;
    private Integer status = 1;
}
