package com.medcos.anesthesia.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.medcos.anesthesia.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_treatment_room")
public class TreatmentRoom extends BaseEntity {
    private Long storeId;
    private String roomCode;
    private String roomName;
    private String floor;
    private Integer status;
}
