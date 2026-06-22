CREATE DATABASE IF NOT EXISTS anesthesia_timer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE anesthesia_timer;

DROP TABLE IF EXISTS t_store;
CREATE TABLE t_store (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    store_code      VARCHAR(32)  NOT NULL COMMENT '门店编码',
    store_name      VARCHAR(64)  NOT NULL COMMENT '门店名称',
    province        VARCHAR(32)  DEFAULT NULL COMMENT '省份',
    city            VARCHAR(32)  DEFAULT NULL COMMENT '城市',
    address         VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    business_start  TIME         NOT NULL COMMENT '营业开始时间',
    business_end    TIME         NOT NULL COMMENT '营业结束时间',
    store_manager   VARCHAR(32)  DEFAULT NULL COMMENT '店长姓名',
    store_manager_phone VARCHAR(16) DEFAULT NULL COMMENT '店长电话',
    store_manager_wecom VARCHAR(64) DEFAULT NULL COMMENT '店长企业微信账号',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    created_by      VARCHAR(64)  DEFAULT NULL,
    updated_by      VARCHAR(64)  DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_store_code (store_code)
) ENGINE=InnoDB COMMENT='门店信息';

DROP TABLE IF EXISTS t_treatment_room;
CREATE TABLE t_treatment_room (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    store_id      BIGINT UNSIGNED NOT NULL COMMENT '所属门店',
    room_code     VARCHAR(32)  NOT NULL COMMENT '治疗室编号',
    room_name     VARCHAR(64)  NOT NULL COMMENT '治疗室名称',
    floor         VARCHAR(16)  DEFAULT NULL COMMENT '楼层',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    created_by    VARCHAR(64)  DEFAULT NULL,
    updated_by    VARCHAR(64)  DEFAULT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_store_room (store_id, room_code),
    KEY idx_store_id (store_id)
) ENGINE=InnoDB COMMENT='治疗室';

DROP TABLE IF EXISTS t_notify_config;
CREATE TABLE t_notify_config (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    store_id        BIGINT UNSIGNED NOT NULL COMMENT '所属门店',
    notify_type     TINYINT      NOT NULL COMMENT '1预提醒 2到点提醒 3超时告警 4升级告警',
    target_role     TINYINT      NOT NULL COMMENT '1执行护士 2治疗医生 3店长 4企业微信群',
    wecom_webhook   VARCHAR(512) DEFAULT NULL COMMENT '企业微信群机器人webhook',
    wecom_user_ids  VARCHAR(512) DEFAULT NULL COMMENT '企业微信用户ID列表，逗号分隔',
    remark          VARCHAR(255) DEFAULT NULL,
    enabled         TINYINT      NOT NULL DEFAULT 1,
    created_by      VARCHAR(64)  DEFAULT NULL,
    updated_by      VARCHAR(64)  DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_store_type_role (store_id, notify_type, target_role)
) ENGINE=InnoDB COMMENT='通知配置';

DROP TABLE IF EXISTS t_project_rule;
CREATE TABLE t_project_rule (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    project_code        VARCHAR(64)  NOT NULL COMMENT '项目编码（对接收银/治疗系统）',
    project_name        VARCHAR(128) NOT NULL COMMENT '项目名称',
    standard_minutes    INT          NOT NULL COMMENT '标准敷麻分钟数',
    min_remove_minutes  INT          NOT NULL COMMENT '最短可揭麻分钟数（低于此时间不可揭）',
    max_safe_minutes    INT          NOT NULL COMMENT '最长安全提醒分钟数（超时风险）',
    pre_remind_minutes  INT          NOT NULL DEFAULT 5 COMMENT '预提醒提前分钟数',
    description         VARCHAR(255) DEFAULT NULL,
    applicable_stores   VARCHAR(1024) DEFAULT NULL COMMENT '适用门店ID列表，逗号分隔，空表示全部门店',
    status              TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    created_by          VARCHAR(64)  DEFAULT NULL,
    updated_by          VARCHAR(64)  DEFAULT NULL,
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_project_code (project_code)
) ENGINE=InnoDB COMMENT='项目规则';

DROP TABLE IF EXISTS t_timer_task;
CREATE TABLE t_timer_task (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    task_no             VARCHAR(64)  NOT NULL COMMENT '任务编号，系统生成',
    source_type         TINYINT      NOT NULL COMMENT '1收银系统 2治疗系统 3护士手动补录',
    source_ref_no       VARCHAR(64)  DEFAULT NULL COMMENT '来源单据号',
    store_id            BIGINT UNSIGNED NOT NULL COMMENT '门店ID',
    room_id             BIGINT UNSIGNED DEFAULT NULL COMMENT '治疗室ID',
    project_rule_id     BIGINT UNSIGNED NOT NULL COMMENT '项目规则ID',
    project_code        VARCHAR(64)  NOT NULL,
    project_name        VARCHAR(128) NOT NULL,
    patient_name        VARCHAR(64)  NOT NULL COMMENT '顾客姓名',
    patient_phone       VARCHAR(16)  DEFAULT NULL COMMENT '顾客电话（脱敏存储）',
    patient_tag         VARCHAR(64)  DEFAULT NULL COMMENT '顾客编号/标签',
    nurse_id            VARCHAR(64)  DEFAULT NULL COMMENT '执行护士账号',
    nurse_name          VARCHAR(64)  DEFAULT NULL COMMENT '执行护士姓名',
    nurse_wecom         VARCHAR(64)  DEFAULT NULL COMMENT '执行护士企业微信',
    doctor_id           VARCHAR(64)  DEFAULT NULL COMMENT '治疗医生账号',
    doctor_name         VARCHAR(64)  DEFAULT NULL COMMENT '治疗医生姓名',
    doctor_wecom        VARCHAR(64)  DEFAULT NULL COMMENT '治疗医生企业微信',
    standard_minutes    INT          NOT NULL COMMENT '本单标准敷麻分钟',
    pre_remind_minutes  INT          NOT NULL COMMENT '本单预提醒提前分钟',
    apply_time          DATETIME     NOT NULL COMMENT '敷贴开始时间（计时起点）',
    pre_remind_time     DATETIME     NOT NULL COMMENT '预提醒时间',
    due_time            DATETIME     NOT NULL COMMENT '标准到点时间',
    max_safe_time       DATETIME     NOT NULL COMMENT '最长安全时间',
    actual_remove_time  DATETIME     DEFAULT NULL COMMENT '实际揭麻时间',
    task_status         TINYINT      NOT NULL DEFAULT 1 COMMENT '1计时中 2已暂停 3已揭麻 4已取消 5已超时',
    pause_start_time    DATETIME     DEFAULT NULL COMMENT '最近一次暂停开始时间',
    total_paused_seconds INT         NOT NULL DEFAULT 0 COMMENT '累计暂停秒数',
    extra_minutes       INT          NOT NULL DEFAULT 0 COMMENT '加时累计分钟',
    pre_reminded        TINYINT      NOT NULL DEFAULT 0 COMMENT '预提醒是否已发送',
    due_notified        TINYINT      NOT NULL DEFAULT 0 COMMENT '到点提醒是否已发送',
    timeout_notified    TINYINT      NOT NULL DEFAULT 0 COMMENT '超时告警是否已发送',
    escalate_notified   TINYINT      NOT NULL DEFAULT 0 COMMENT '升级告警是否已发送',
    confirm_cost_seconds INT         DEFAULT NULL COMMENT '到点后确认揭麻耗时（秒）',
    remark              VARCHAR(500) DEFAULT NULL,
    created_by          VARCHAR(64)  DEFAULT NULL,
    updated_by          VARCHAR(64)  DEFAULT NULL,
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted             TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_no (task_no),
    KEY idx_store_status (store_id, task_status),
    KEY idx_source_ref (source_type, source_ref_no),
    KEY idx_apply_time (apply_time),
    KEY idx_due_time (due_time)
) ENGINE=InnoDB COMMENT='计时任务';

DROP TABLE IF EXISTS t_notify_record;
CREATE TABLE t_notify_record (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    task_id         BIGINT UNSIGNED NOT NULL COMMENT '关联任务ID',
    store_id        BIGINT UNSIGNED NOT NULL COMMENT '门店ID',
    notify_type     TINYINT      NOT NULL COMMENT '1预提醒 2到点提醒 3超时告警 4升级告警',
    target_role     TINYINT      NOT NULL COMMENT '1执行护士 2治疗医生 3店长 4企业微信群',
    channel         TINYINT      NOT NULL COMMENT '1企业微信 2短信 3站内信',
    wecom_webhook   VARCHAR(512) DEFAULT NULL,
    receiver        VARCHAR(255) DEFAULT NULL COMMENT '接收人账号/号码，逗号分隔',
    content         TEXT         NOT NULL COMMENT '推送内容',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '0待发送 1发送成功 2发送失败',
    send_time       DATETIME     DEFAULT NULL,
    error_msg       VARCHAR(500) DEFAULT NULL,
    delivery_ack    TINYINT      DEFAULT 0 COMMENT '企业微信送达确认 0未知 1确认 2未确认',
    ack_time        DATETIME     DEFAULT NULL,
    created_by      VARCHAR(64)  DEFAULT NULL,
    updated_by      VARCHAR(64)  DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_task_type (task_id, notify_type),
    KEY idx_store_time (store_id, created_at)
) ENGINE=InnoDB COMMENT='消息发送记录';

DROP TABLE IF EXISTS t_task_audit;
CREATE TABLE t_task_audit (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    task_id         BIGINT UNSIGNED NOT NULL,
    store_id        BIGINT UNSIGNED NOT NULL,
    action_type     TINYINT      NOT NULL COMMENT '1创建 2加时 3暂停 4恢复 5取消 6揭麻 7修改参数',
    action_name     VARCHAR(32)  NOT NULL,
    before_value    TEXT         DEFAULT NULL COMMENT '变更前快照（JSON）',
    after_value     TEXT         DEFAULT NULL COMMENT '变更后快照（JSON）',
    change_minutes  INT          DEFAULT NULL COMMENT '加时/减时分钟数',
    reason          VARCHAR(500) NOT NULL COMMENT '操作原因（必填）',
    operator_id     VARCHAR(64)  NOT NULL COMMENT '操作人账号',
    operator_name   VARCHAR(64)  NOT NULL COMMENT '操作人姓名',
    operator_role   TINYINT      NOT NULL COMMENT '1护士 2医生 3店长 4运营 5系统',
    created_by      VARCHAR(64)  DEFAULT NULL,
    updated_by      VARCHAR(64)  DEFAULT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_task_id (task_id),
    KEY idx_store_action (store_id, action_type),
    KEY idx_operator (operator_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='操作审计';

DROP TABLE IF EXISTS t_staff;
CREATE TABLE t_staff (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    store_id        BIGINT UNSIGNED NOT NULL,
    staff_no        VARCHAR(64)  NOT NULL COMMENT '员工工号',
    staff_name      VARCHAR(64)  NOT NULL,
    staff_role      TINYINT      NOT NULL COMMENT '1护士 2医生 3店长 4运营',
    wecom_userid    VARCHAR(64)  DEFAULT NULL COMMENT '企业微信userid',
    phone           VARCHAR(16)  DEFAULT NULL,
    status          TINYINT      NOT NULL DEFAULT 1,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_staff_no (staff_no),
    KEY idx_store_role (store_id, staff_role)
) ENGINE=InnoDB COMMENT='员工信息';
