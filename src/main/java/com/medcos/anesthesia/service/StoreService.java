package com.medcos.anesthesia.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medcos.anesthesia.common.BizException;
import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.dto.store.*;
import com.medcos.anesthesia.entity.*;
import com.medcos.anesthesia.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreMapper storeMapper;
    private final TreatmentRoomMapper roomMapper;
    private final NotifyConfigMapper notifyConfigMapper;
    private final StaffMapper staffMapper;

    @Transactional(rollbackFor = Exception.class)
    public Long saveStore(StoreSaveDTO dto) {
        Store store = new Store();
        BeanUtils.copyProperties(dto, store);
        if (dto.getId() == null) {
            Long exists = storeMapper.selectCount(new LambdaQueryWrapper<Store>()
                    .eq(Store::getStoreCode, dto.getStoreCode()));
            if (exists > 0) {
                throw new BizException("门店编码已存在");
            }
            storeMapper.insert(store);
        } else {
            storeMapper.updateById(store);
        }
        return store.getId();
    }

    public PageResult<Store> pageStore(StoreQueryDTO q) {
        LambdaQueryWrapper<Store> w = new LambdaQueryWrapper<>();
        if (q.getStatus() != null) w.eq(Store::getStatus, q.getStatus());
        if (StrUtil.isNotBlank(q.getProvince())) w.eq(Store::getProvince, q.getProvince());
        if (StrUtil.isNotBlank(q.getCity())) w.eq(Store::getCity, q.getCity());
        if (StrUtil.isNotBlank(q.getKeyword())) {
            w.and(x -> x.like(Store::getStoreName, q.getKeyword()).or().like(Store::getStoreCode, q.getKeyword()));
        }
        w.orderByDesc(Store::getId);
        IPage<Store> page = storeMapper.selectPage(Page.of(q.getPageNum(), q.getPageSize()), w);
        return PageResult.of(page.getTotal(), q.getPageNum(), q.getPageSize(), page.getRecords());
    }

    public Store getStore(Long id) {
        return storeMapper.selectById(id);
    }

    public List<Store> listAllEnabled() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1).orderByAsc(Store::getStoreCode));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long saveRoom(RoomSaveDTO dto) {
        TreatmentRoom room = new TreatmentRoom();
        BeanUtils.copyProperties(dto, room);
        if (dto.getId() == null) {
            Long exists = roomMapper.selectCount(new LambdaQueryWrapper<TreatmentRoom>()
                    .eq(TreatmentRoom::getStoreId, dto.getStoreId())
                    .eq(TreatmentRoom::getRoomCode, dto.getRoomCode()));
            if (exists > 0) {
                throw new BizException("该门店下治疗室编号已存在");
            }
            roomMapper.insert(room);
        } else {
            roomMapper.updateById(room);
        }
        return room.getId();
    }

    public List<TreatmentRoom> listRoomsByStore(Long storeId) {
        return roomMapper.selectList(new LambdaQueryWrapper<TreatmentRoom>()
                .eq(TreatmentRoom::getStoreId, storeId)
                .eq(TreatmentRoom::getStatus, 1)
                .orderByAsc(TreatmentRoom::getRoomCode));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long saveNotifyConfig(NotifyConfigSaveDTO dto) {
        NotifyConfig cfg = new NotifyConfig();
        BeanUtils.copyProperties(dto, cfg);
        if (dto.getId() == null) {
            notifyConfigMapper.insert(cfg);
        } else {
            notifyConfigMapper.updateById(cfg);
        }
        return cfg.getId();
    }

    public List<NotifyConfig> listNotifyConfigByStore(Long storeId, Integer notifyType) {
        LambdaQueryWrapper<NotifyConfig> w = new LambdaQueryWrapper<>();
        w.eq(NotifyConfig::getStoreId, storeId).eq(NotifyConfig::getEnabled, 1);
        if (notifyType != null) w.eq(NotifyConfig::getNotifyType, notifyType);
        return notifyConfigMapper.selectList(w);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long saveStaff(StaffSaveDTO dto) {
        Staff s = new Staff();
        BeanUtils.copyProperties(dto, s);
        if (dto.getId() == null) {
            Long exists = staffMapper.selectCount(new LambdaQueryWrapper<Staff>()
                    .eq(Staff::getStaffNo, dto.getStaffNo()));
            if (exists > 0) throw new BizException("员工工号已存在");
            staffMapper.insert(s);
        } else {
            staffMapper.updateById(s);
        }
        return s.getId();
    }

    public List<Staff> listStaffByStore(Long storeId, Integer staffRole) {
        LambdaQueryWrapper<Staff> w = new LambdaQueryWrapper<>();
        w.eq(Staff::getStoreId, storeId).eq(Staff::getStatus, 1);
        if (staffRole != null) w.eq(Staff::getStaffRole, staffRole);
        return staffMapper.selectList(w.orderByAsc(Staff::getStaffName));
    }

    public Staff getStaffByNo(String staffNo) {
        return staffMapper.selectOne(new LambdaQueryWrapper<Staff>()
                .eq(Staff::getStaffNo, staffNo).last("LIMIT 1"));
    }
}
