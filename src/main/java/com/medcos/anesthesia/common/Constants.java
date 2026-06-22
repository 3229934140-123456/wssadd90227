package com.medcos.anesthesia.common;

public final class Constants {
    private Constants() {}

    public static final int SOURCE_CASHIER = 1;
    public static final int SOURCE_TREATMENT = 2;
    public static final int SOURCE_MANUAL = 3;

    public static final int TASK_STATUS_TIMING = 1;
    public static final int TASK_STATUS_PAUSED = 2;
    public static final int TASK_STATUS_REMOVED = 3;
    public static final int TASK_STATUS_CANCELLED = 4;
    public static final int TASK_STATUS_TIMEOUT = 5;

    public static final int NOTIFY_PRE = 1;
    public static final int NOTIFY_DUE = 2;
    public static final int NOTIFY_TIMEOUT = 3;
    public static final int NOTIFY_ESCALATE = 4;

    public static final int ROLE_NURSE = 1;
    public static final int ROLE_DOCTOR = 2;
    public static final int ROLE_MANAGER = 3;
    public static final int ROLE_WECOM_GROUP = 4;
    public static final int ROLE_OPERATION = 6;
    public static final int ROLE_SYSTEM = 5;

    public static final int CHANNEL_WECOM = 1;
    public static final int CHANNEL_SMS = 2;
    public static final int CHANNEL_INNER = 3;

    public static final int AUDIT_CREATE = 1;
    public static final int AUDIT_EXTEND = 2;
    public static final int AUDIT_PAUSE = 3;
    public static final int AUDIT_RESUME = 4;
    public static final int AUDIT_CANCEL = 5;
    public static final int AUDIT_REMOVE = 6;
    public static final int AUDIT_MODIFY = 7;

    public static final int STATUS_ENABLED = 1;
    public static final int STATUS_DISABLED = 0;
}
