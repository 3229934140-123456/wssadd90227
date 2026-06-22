DROP TABLE IF EXISTS t_staff;
DROP TABLE IF EXISTS t_task_audit;
DROP TABLE IF EXISTS t_notify_record;
DROP TABLE IF EXISTS t_timer_task;
DROP TABLE IF EXISTS t_project_rule;
DROP TABLE IF EXISTS t_notify_config;
DROP TABLE IF EXISTS t_treatment_room;
DROP TABLE IF EXISTS t_store;

CREATE TABLE t_store (
    id              BIGINT IDENTITY PRIMARY KEY,
    store_code      VARCHAR(32)  NOT NULL,
    store_name      VARCHAR(64)  NOT NULL,
    province        VARCHAR(32),
    city            VARCHAR(32),
    address         VARCHAR(255),
    business_start  TIME         NOT NULL,
    business_end    TIME         NOT NULL,
    store_manager   VARCHAR(32),
    store_manager_phone VARCHAR(16),
    store_manager_wecom VARCHAR(64),
    status          TINYINT      NOT NULL DEFAULT 1,
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    UNIQUE (store_code)
);

CREATE TABLE t_treatment_room (
    id            BIGINT IDENTITY PRIMARY KEY,
    store_id      BIGINT       NOT NULL,
    room_code     VARCHAR(32)  NOT NULL,
    room_name     VARCHAR(64)  NOT NULL,
    floor         VARCHAR(16),
    status        TINYINT      NOT NULL DEFAULT 1,
    created_by    VARCHAR(64),
    updated_by    VARCHAR(64),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    UNIQUE (store_id, room_code)
);

CREATE TABLE t_notify_config (
    id              BIGINT IDENTITY PRIMARY KEY,
    store_id        BIGINT       NOT NULL,
    notify_type     TINYINT      NOT NULL,
    target_role     TINYINT      NOT NULL,
    wecom_webhook   VARCHAR(512),
    wecom_user_ids  VARCHAR(512),
    remark          VARCHAR(255),
    enabled         TINYINT      NOT NULL DEFAULT 1,
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE t_project_rule (
    id                  BIGINT IDENTITY PRIMARY KEY,
    project_code        VARCHAR(64)  NOT NULL,
    project_name        VARCHAR(128) NOT NULL,
    standard_minutes    INT          NOT NULL,
    min_remove_minutes  INT          NOT NULL,
    max_safe_minutes    INT          NOT NULL,
    pre_remind_minutes  INT          NOT NULL DEFAULT 5,
    description         VARCHAR(255),
    applicable_stores   VARCHAR(1024),
    status              TINYINT      NOT NULL DEFAULT 1,
    created_by          VARCHAR(64),
    updated_by          VARCHAR(64),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             TINYINT      NOT NULL DEFAULT 0,
    UNIQUE (project_code)
);

CREATE TABLE t_timer_task (
    id                  BIGINT IDENTITY PRIMARY KEY,
    task_no             VARCHAR(64)  NOT NULL,
    source_type         TINYINT      NOT NULL,
    source_ref_no       VARCHAR(64),
    store_id            BIGINT       NOT NULL,
    room_id             BIGINT,
    project_rule_id     BIGINT       NOT NULL,
    project_code        VARCHAR(64)  NOT NULL,
    project_name        VARCHAR(128) NOT NULL,
    patient_name        VARCHAR(64)  NOT NULL,
    patient_phone       VARCHAR(16),
    patient_tag         VARCHAR(64),
    nurse_id            VARCHAR(64),
    nurse_name          VARCHAR(64),
    nurse_wecom         VARCHAR(64),
    doctor_id           VARCHAR(64),
    doctor_name         VARCHAR(64),
    doctor_wecom        VARCHAR(64),
    standard_minutes    INT          NOT NULL,
    pre_remind_minutes  INT          NOT NULL,
    apply_time          TIMESTAMP    NOT NULL,
    pre_remind_time     TIMESTAMP    NOT NULL,
    due_time            TIMESTAMP    NOT NULL,
    max_safe_time       TIMESTAMP    NOT NULL,
    actual_remove_time  TIMESTAMP,
    task_status         TINYINT      NOT NULL DEFAULT 1,
    pause_start_time    TIMESTAMP,
    total_paused_seconds INT         NOT NULL DEFAULT 0,
    extra_minutes       INT          NOT NULL DEFAULT 0,
    pre_reminded        TINYINT      NOT NULL DEFAULT 0,
    due_notified        TINYINT      NOT NULL DEFAULT 0,
    timeout_notified    TINYINT      NOT NULL DEFAULT 0,
    escalate_notified   TINYINT      NOT NULL DEFAULT 0,
    confirm_cost_seconds INT,
    remark              VARCHAR(500),
    created_by          VARCHAR(64),
    updated_by          VARCHAR(64),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             TINYINT      NOT NULL DEFAULT 0,
    UNIQUE (task_no)
);

CREATE TABLE t_notify_record (
    id              BIGINT IDENTITY PRIMARY KEY,
    task_id         BIGINT       NOT NULL,
    store_id        BIGINT       NOT NULL,
    notify_type     TINYINT      NOT NULL,
    target_role     TINYINT      NOT NULL,
    channel         TINYINT      NOT NULL,
    wecom_webhook   VARCHAR(512),
    receiver        VARCHAR(255),
    content         CLOB         NOT NULL,
    status          TINYINT      NOT NULL DEFAULT 0,
    send_time       TIMESTAMP,
    error_msg       VARCHAR(500),
    delivery_ack    TINYINT      DEFAULT 0,
    ack_time        TIMESTAMP,
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE t_task_audit (
    id              BIGINT IDENTITY PRIMARY KEY,
    task_id         BIGINT       NOT NULL,
    store_id        BIGINT       NOT NULL,
    action_type     TINYINT      NOT NULL,
    action_name     VARCHAR(32)  NOT NULL,
    before_value    CLOB,
    after_value     CLOB,
    change_minutes  INT,
    reason          VARCHAR(500) NOT NULL,
    operator_id     VARCHAR(64)  NOT NULL,
    operator_name   VARCHAR(64)  NOT NULL,
    operator_role   TINYINT      NOT NULL,
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE t_staff (
    id              BIGINT IDENTITY PRIMARY KEY,
    store_id        BIGINT       NOT NULL,
    staff_no        VARCHAR(64)  NOT NULL,
    staff_name      VARCHAR(64)  NOT NULL,
    staff_role      TINYINT      NOT NULL,
    wecom_userid    VARCHAR(64),
    phone           VARCHAR(16),
    status          TINYINT      NOT NULL DEFAULT 1,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         TINYINT      NOT NULL DEFAULT 0,
    UNIQUE (staff_no)
);
