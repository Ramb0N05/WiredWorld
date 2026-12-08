package com.wiredworld.core;

/** Roles of active devices (REQ-DOC-03 label values). */
public enum DeviceRole {
    COMPUTER("computer"),
    ROUTER("router"),
    MODEM("modem"),
    BROWSER("browser"),
    ADMIN_BROWSER("admin_browser");

    private final String labelValue;

    DeviceRole(String labelValue) {
        this.labelValue = labelValue;
    }

    public String labelValue() {
        return labelValue;
    }
}
