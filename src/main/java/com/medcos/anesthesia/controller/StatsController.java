package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.R;
import com.medcos.anesthesia.dto.stats.DashboardStats;
import com.medcos.anesthesia.dto.stats.StatsQueryDTO;
import com.medcos.anesthesia.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/dashboard")
    public R<DashboardStats> dashboard(StatsQueryDTO q) {
        return R.ok(statsService.dashboard(q));
    }
}
