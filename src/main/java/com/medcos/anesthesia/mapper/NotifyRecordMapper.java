package com.medcos.anesthesia.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medcos.anesthesia.entity.NotifyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface NotifyRecordMapper extends BaseMapper<NotifyRecord> {

    @Select("SELECT store_id, " +
            "COUNT(*) total, " +
            "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) success_cnt " +
            "FROM t_notify_record WHERE created_at BETWEEN #{start} AND #{end} GROUP BY store_id")
    List<Map<String, Object>> statDeliveryByStore(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
