package com.medcos.anesthesia.controller;

import com.medcos.anesthesia.common.R;
import com.medcos.anesthesia.common.PageResult;
import com.medcos.anesthesia.dto.store.*;
import com.medcos.anesthesia.entity.*;
import com.medcos.anesthesia.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping
    public R<Long> saveStore(@Valid @RequestBody StoreSaveDTO dto) {
        return R.ok(storeService.saveStore(dto));
    }

    @GetMapping("/{id}")
    public R<Store> getStore(@PathVariable Long id) {
        return R.ok(storeService.getStore(id));
    }

    @GetMapping("/page")
    public R<PageResult<Store>> pageStore(StoreQueryDTO q) {
        return R.ok(storeService.pageStore(q));
    }

    @GetMapping("/list-enabled")
    public R<List<Store>> listEnabled() {
        return R.ok(storeService.listAllEnabled());
    }

    @PostMapping("/room")
    public R<Long> saveRoom(@Valid @RequestBody RoomSaveDTO dto) {
        return R.ok(storeService.saveRoom(dto));
    }

    @GetMapping("/room/list")
    public R<List<TreatmentRoom>> listRooms(@RequestParam Long storeId) {
        return R.ok(storeService.listRoomsByStore(storeId));
    }

    @PostMapping("/notify-config")
    public R<Long> saveNotifyConfig(@Valid @RequestBody NotifyConfigSaveDTO dto) {
        return R.ok(storeService.saveNotifyConfig(dto));
    }

    @GetMapping("/notify-config/list")
    public R<List<NotifyConfig>> listNotifyConfig(@RequestParam Long storeId,
                                                  @RequestParam(required = false) Integer notifyType) {
        return R.ok(storeService.listNotifyConfigByStore(storeId, notifyType));
    }

    @PostMapping("/staff")
    public R<Long> saveStaff(@Valid @RequestBody StaffSaveDTO dto) {
        return R.ok(storeService.saveStaff(dto));
    }

    @GetMapping("/staff/list")
    public R<List<Staff>> listStaff(@RequestParam Long storeId,
                                    @RequestParam(required = false) Integer staffRole) {
        return R.ok(storeService.listStaffByStore(storeId, staffRole));
    }
}
