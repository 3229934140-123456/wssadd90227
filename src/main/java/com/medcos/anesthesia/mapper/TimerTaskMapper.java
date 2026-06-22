package com.medcos.anesthesia.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medcos.anesthesia.entity.TimerTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface TimerTaskMapper extends BaseMapper<TimerTask> {

    @Select("SELECT id, task_status FROM t_timer_task WHERE task_status IN (1,2,5) AND deleted = 0 LIMIT #{limit}")
    List<Map<String, Object>> listActiveTasksSimple(@Param("limit") int limit);

    @Select("SELECT store_id, COUNT(*) total, SUM(CASE WHEN task_status = 5 THEN 1 ELSE 0 END) timeout_cnt " +
            "FROM t_timer_task WHERE apply_time BETWEEN #{start} AND #{end} GROUP BY store_id")
    List<Map<String, Object>> statTimeoutByStore(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
