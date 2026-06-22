package com.medcos.anesthesia.config;

import com.medcos.anesthesia.common.Constants;
import com.medcos.anesthesia.entity.*;
import com.medcos.anesthesia.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataInitializer implements ApplicationRunner {

    private final StoreMapper storeMapper;
    private final TreatmentRoomMapper roomMapper;
    private final NotifyConfigMapper notifyConfigMapper;
    private final StaffMapper staffMapper;
    private final ProjectRuleMapper projectRuleMapper;
    private final TimerTaskMapper taskMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        Long storeCount = storeMapper.selectCount(null);
        if (storeCount != null && storeCount > 0) {
            log.info("已有门店数据，跳过示例数据初始化");
            return;
        }

        log.info("正在初始化示例数据（dev环境）...");

        Store s1 = new Store();
        s1.setStoreCode("SH001");
        s1.setStoreName("上海静安旗舰店");
        s1.setProvince("上海");
        s1.setCity("上海市");
        s1.setAddress("静安区南京西路888号");
        s1.setBusinessStart(LocalTime.of(9, 0));
        s1.setBusinessEnd(LocalTime.of(21, 0));
        s1.setStoreManager("王店长");
        s1.setStoreManagerPhone("13800000001");
        s1.setStoreManagerWecom("wangdianzhang");
        s1.setStatus(1);
        storeMapper.insert(s1);

        Store s2 = new Store();
        s2.setStoreCode("BJ001");
        s2.setStoreName("北京朝阳门店");
        s2.setProvince("北京");
        s2.setCity("北京市");
        s2.setAddress("朝阳区建国路99号");
        s2.setBusinessStart(LocalTime.of(9, 30));
        s2.setBusinessEnd(LocalTime.of(21, 30));
        s2.setStoreManager("李店长");
        s2.setStoreManagerPhone("13800000002");
        s2.setStoreManagerWecom("lidianzhang");
        s2.setStatus(1);
        storeMapper.insert(s2);

        String[] rooms1 = {"A01", "A02", "B01", "B02"};
        String[] roomNames1 = {"治疗室A01", "治疗室A02", "治疗室B01", "治疗室B02"};
        for (int i = 0; i < rooms1.length; i++) {
            TreatmentRoom r = new TreatmentRoom();
            r.setStoreId(s1.getId());
            r.setRoomCode(rooms1[i]);
            r.setRoomName(roomNames1[i]);
            r.setFloor(i < 2 ? "2F" : "3F");
            r.setStatus(1);
            roomMapper.insert(r);
        }

        TreatmentRoom r = new TreatmentRoom();
        r.setStoreId(s2.getId());
        r.setRoomCode("A01");
        r.setRoomName("治疗室A01");
        r.setFloor("1F");
        r.setStatus(1);
        roomMapper.insert(r);

        NotifyConfig nc1 = new NotifyConfig();
        nc1.setStoreId(s1.getId());
        nc1.setNotifyType(1);
        nc1.setTargetRole(1);
        nc1.setRemark("预提醒-护士");
        nc1.setEnabled(1);
        notifyConfigMapper.insert(nc1);

        NotifyConfig nc2 = new NotifyConfig();
        nc2.setStoreId(s1.getId());
        nc2.setNotifyType(2);
        nc2.setTargetRole(1);
        nc2.setRemark("到点提醒-护士");
        nc2.setEnabled(1);
        notifyConfigMapper.insert(nc2);

        NotifyConfig nc3 = new NotifyConfig();
        nc3.setStoreId(s1.getId());
        nc3.setNotifyType(2);
        nc3.setTargetRole(2);
        nc3.setRemark("到点提醒-医生");
        nc3.setEnabled(1);
        notifyConfigMapper.insert(nc3);

        NotifyConfig nc4 = new NotifyConfig();
        nc4.setStoreId(s1.getId());
        nc4.setNotifyType(3);
        nc4.setTargetRole(3);
        nc4.setRemark("超时告警-店长");
        nc4.setEnabled(1);
        notifyConfigMapper.insert(nc4);

        NotifyConfig nc5 = new NotifyConfig();
        nc5.setStoreId(s1.getId());
        nc5.setNotifyType(4);
        nc5.setTargetRole(4);
        nc5.setWecomWebhook("https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=demo");
        nc5.setRemark("升级告警-门店群");
        nc5.setEnabled(1);
        notifyConfigMapper.insert(nc5);

        NotifyConfig nc6 = new NotifyConfig();
        nc6.setStoreId(s2.getId());
        nc6.setNotifyType(2);
        nc6.setTargetRole(1);
        nc6.setRemark("到点提醒-护士");
        nc6.setEnabled(1);
        notifyConfigMapper.insert(nc6);

        Staff nurse1 = new Staff();
        nurse1.setStoreId(s1.getId());
        nurse1.setStaffNo("N001");
        nurse1.setStaffName("张护士");
        nurse1.setStaffRole(1);
        nurse1.setWecomUserid("zhanghushi");
        nurse1.setPhone("13810000001");
        nurse1.setStatus(1);
        staffMapper.insert(nurse1);

        Staff nurse2 = new Staff();
        nurse2.setStoreId(s1.getId());
        nurse2.setStaffNo("N002");
        nurse2.setStaffName("刘护士");
        nurse2.setStaffRole(1);
        nurse2.setWecomUserid("liuhushi");
        nurse2.setPhone("13810000002");
        nurse2.setStatus(1);
        staffMapper.insert(nurse2);

        Staff doc1 = new Staff();
        doc1.setStoreId(s1.getId());
        doc1.setStaffNo("D001");
        doc1.setStaffName("陈医生");
        doc1.setStaffRole(2);
        doc1.setWecomUserid("chenyisheng");
        doc1.setPhone("13910000001");
        doc1.setStatus(1);
        staffMapper.insert(doc1);

        ProjectRule pr1 = new ProjectRule();
        pr1.setProjectCode("PRJ-001");
        pr1.setProjectName("水光针");
        pr1.setStandardMinutes(30);
        pr1.setMinRemoveMinutes(20);
        pr1.setMaxSafeMinutes(60);
        pr1.setPreRemindMinutes(5);
        pr1.setDescription("基础水光项目，标准敷麻30分钟");
        pr1.setApplicableStores("");
        pr1.setStatus(1);
        projectRuleMapper.insert(pr1);

        ProjectRule pr2 = new ProjectRule();
        pr2.setProjectCode("PRJ-002");
        pr2.setProjectName("热玛吉");
        pr2.setStandardMinutes(45);
        pr2.setMinRemoveMinutes(30);
        pr2.setMaxSafeMinutes(90);
        pr2.setPreRemindMinutes(10);
        pr2.setDescription("热玛吉抗衰项目，敷麻时间较长");
        pr2.setApplicableStores("");
        pr2.setStatus(1);
        projectRuleMapper.insert(pr2);

        ProjectRule pr3 = new ProjectRule();
        pr3.setProjectCode("PRJ-003");
        pr3.setProjectName("光子嫩肤");
        pr3.setStandardMinutes(20);
        pr3.setMinRemoveMinutes(15);
        pr3.setMaxSafeMinutes(45);
        pr3.setPreRemindMinutes(3);
        pr3.setDescription("光子项目，敷麻时间较短");
        pr3.setApplicableStores("");
        pr3.setStatus(1);
        projectRuleMapper.insert(pr3);

        LocalDateTime applyTime = LocalDateTime.now().minusMinutes(15);
        int std = 30;
        int preMin = 5;
        TimerTask task = new TimerTask();
        task.setTaskNo("AT" + System.currentTimeMillis());
        task.setSourceType(3);
        task.setSourceRefNo("");
        task.setStoreId(s1.getId());
        task.setRoomId(1L);
        task.setProjectRuleId(pr1.getId());
        task.setProjectCode(pr1.getProjectCode());
        task.setProjectName(pr1.getProjectName());
        task.setPatientName("王女士");
        task.setPatientPhone("138****1234");
        task.setPatientTag("VIP-0001");
        task.setNurseId("N001");
        task.setNurseName("张护士");
        task.setNurseWecom("zhanghushi");
        task.setDoctorId("D001");
        task.setDoctorName("陈医生");
        task.setDoctorWecom("chenyisheng");
        task.setStandardMinutes(std);
        task.setPreRemindMinutes(preMin);
        task.setApplyTime(applyTime);
        task.setPreRemindTime(applyTime.plusMinutes(std - preMin));
        task.setDueTime(applyTime.plusMinutes(std));
        task.setMaxSafeTime(applyTime.plusMinutes(60));
        task.setTaskStatus(Constants.TASK_STATUS_TIMING);
        task.setTotalPausedSeconds(0);
        task.setExtraMinutes(0);
        task.setPreReminded(0);
        task.setDueNotified(0);
        task.setTimeoutNotified(0);
        task.setEscalateNotified(0);
        task.setRemark("示例任务，护士手动补录");
        taskMapper.insert(task);

        log.info("示例数据初始化完成：2家门店、5个治疗室、6条通知配置、3个项目规则、1个计时任务、3位员工");
        log.info("可通过 GET /api/store/list-enabled 查看门店列表");
        log.info("可通过 GET /api/project-rule/list-by-store 查看项目规则");
        log.info("可通过 GET /api/task/page 查看计时任务");
    }
}
