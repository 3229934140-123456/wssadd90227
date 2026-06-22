package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.common.R;
import com.medcos.anesthesia.dto.project.ProjectRuleQueryDTO;
import com.medcos.anesthesia.dto.project.ProjectRuleSaveDTO;
import com.medcos.anesthesia.entity.ProjectRule;
import com.medcos.anesthesia.service.ProjectRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/project-rule")
@RequiredArgsConstructor
public class ProjectRuleController {

    private final ProjectRuleService projectRuleService;

    @PostMapping
    public R<Long> save(@Valid @RequestBody ProjectRuleSaveDTO dto) {
        return R.ok(projectRuleService.save(dto));
    }

    @GetMapping("/{id}")
    public R<ProjectRule> get(@PathVariable Long id) {
        return R.ok(projectRuleService.get(id));
    }

    @GetMapping("/page")
    public R<PageResult<ProjectRule>> page(ProjectRuleQueryDTO q) {
        return R.ok(projectRuleService.page(q));
    }

    @GetMapping("/list-by-store")
    public R<List<ProjectRule>> listByStore(@RequestParam(required = false) Long storeId) {
        return R.ok(projectRuleService.listEnabledByStore(storeId));
    }

    @GetMapping("/by-code")
    public R<ProjectRule> byCode(@RequestParam String projectCode) {
        return R.ok(projectRuleService.getByCode(projectCode));
    }
}
