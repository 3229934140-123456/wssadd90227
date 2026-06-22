package com.medcos.anesthesia.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medcos.anesthesia.common.BizException;
import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.dto.project.ProjectRuleQueryDTO;
import com.medcos.anesthesia.dto.project.ProjectRuleSaveDTO;
import com.medcos.anesthesia.entity.ProjectRule;
import com.medcos.anesthesia.mapper.ProjectRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectRuleService {

    private final ProjectRuleMapper projectRuleMapper;

    @Transactional(rollbackFor = Exception.class)
    public Long save(ProjectRuleSaveDTO dto) {
        if (dto.getMinRemoveMinutes() > dto.getStandardMinutes()) {
            throw new BizException("最短可揭麻时间不能大于标准敷麻时间");
        }
        if (dto.getStandardMinutes() >= dto.getMaxSafeMinutes()) {
            throw new BizException("最长安全提醒时间必须大于标准敷麻时间");
        }
        if (dto.getPreRemindMinutes() >= dto.getStandardMinutes()) {
            throw new BizException("预提醒提前分钟数必须小于标准敷麻时间");
        }
        ProjectRule rule = new ProjectRule();
        BeanUtils.copyProperties(dto, rule);
        if (dto.getId() == null) {
            Long exists = projectRuleMapper.selectCount(new LambdaQueryWrapper<ProjectRule>()
                    .eq(ProjectRule::getProjectCode, dto.getProjectCode()));
            if (exists > 0) throw new BizException("项目编码已存在");
            projectRuleMapper.insert(rule);
        } else {
            projectRuleMapper.updateById(rule);
        }
        return rule.getId();
    }

    public PageResult<ProjectRule> page(ProjectRuleQueryDTO q) {
        LambdaQueryWrapper<ProjectRule> w = new LambdaQueryWrapper<>();
        if (q.getStatus() != null) w.eq(ProjectRule::getStatus, q.getStatus());
        if (StrUtil.isNotBlank(q.getKeyword())) {
            w.and(x -> x.like(ProjectRule::getProjectName, q.getKeyword())
                    .or().like(ProjectRule::getProjectCode, q.getKeyword()));
        }
        if (q.getStoreId() != null) {
            w.and(x -> x.isNull(ProjectRule::getApplicableStores)
                    .or().eq(ProjectRule::getApplicableStores, "")
                    .or().apply("FIND_IN_SET({0}, applicable_stores)", q.getStoreId()));
        }
        w.orderByDesc(ProjectRule::getId);
        IPage<ProjectRule> page = projectRuleMapper.selectPage(Page.of(q.getPageNum(), q.getPageSize()), w);
        return PageResult.of(page.getTotal(), q.getPageNum(), q.getPageSize(), page.getRecords());
    }

    public ProjectRule get(Long id) {
        return projectRuleMapper.selectById(id);
    }

    public ProjectRule getByCode(String projectCode) {
        return projectRuleMapper.selectOne(new LambdaQueryWrapper<ProjectRule>()
                .eq(ProjectRule::getProjectCode, projectCode)
                .eq(ProjectRule::getStatus, 1)
                .last("LIMIT 1"));
    }

    public List<ProjectRule> listEnabledByStore(Long storeId) {
        LambdaQueryWrapper<ProjectRule> w = new LambdaQueryWrapper<>();
        w.eq(ProjectRule::getStatus, 1);
        if (storeId != null) {
            w.and(x -> x.isNull(ProjectRule::getApplicableStores)
                    .or().eq(ProjectRule::getApplicableStores, "")
                    .or().apply("FIND_IN_SET({0}, applicable_stores)", storeId));
        }
        w.orderByAsc(ProjectRule::getProjectCode);
        return projectRuleMapper.selectList(w);
    }

    public boolean isApplicableTo(ProjectRule rule, Long storeId) {
        if (rule == null || storeId == null) return false;
        if (StrUtil.isBlank(rule.getApplicableStores())) return true;
        Set<Long> ids = Arrays.stream(rule.getApplicableStores().split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .map(Long::valueOf)
                .collect(Collectors.toSet());
        return ids.contains(storeId);
    }
}
