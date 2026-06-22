package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.common.R;
import com.medcos.anesthesia.dto.task.TaskActionDTO;
import com.medcos.anesthesia.dto.task.TaskCreateDTO;
import com.medcos.anesthesia.dto.task.TaskQueryDTO;
import com.medcos.anesthesia.entity.TimerTask;
import com.medcos.anesthesia.service.TimerTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TimerTaskController {

    private final TimerTaskService timerTaskService;

    @PostMapping
    public R<TimerTask> create(@Valid @RequestBody TaskCreateDTO dto) {
        return R.ok(timerTaskService.createTask(dto));
    }

    @GetMapping("/{id}")
    public R<TimerTask> get(@PathVariable Long id) {
        return R.ok(timerTaskService.get(id));
    }

    @GetMapping("/by-no/{taskNo}")
    public R<TimerTask> getByNo(@PathVariable String taskNo) {
        return R.ok(timerTaskService.getByTaskNo(taskNo));
    }

    @GetMapping("/page")
    public R<PageResult<TimerTask>> page(TaskQueryDTO q) {
        return R.ok(timerTaskService.page(q));
    }

    @PostMapping("/extend")
    public R<TimerTask> extend(@Valid @RequestBody TaskActionDTO dto) {
        return R.ok(timerTaskService.extendTime(dto));
    }

    @PostMapping("/pause")
    public R<TimerTask> pause(@Valid @RequestBody TaskActionDTO dto) {
        return R.ok(timerTaskService.pause(dto));
    }

    @PostMapping("/resume")
    public R<TimerTask> resume(@Valid @RequestBody TaskActionDTO dto) {
        return R.ok(timerTaskService.resume(dto));
    }

    @PostMapping("/cancel")
    public R<TimerTask> cancel(@Valid @RequestBody TaskActionDTO dto) {
        return R.ok(timerTaskService.cancel(dto));
    }

    @PostMapping("/remove")
    public R<TimerTask> remove(@Valid @RequestBody TaskActionDTO dto) {
        return R.ok(timerTaskService.removeAnesthesia(dto));
    }
}
