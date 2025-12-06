package com.solar.monitor.common.constant;

/**
 * System constants
 */
public class Constants {

    public static final String SYSTEM_NAME = "Solar Monitor System";
    public static final String VERSION = "1.0.0";

    // Device Status
    public static final String DEVICE_STATUS_ONLINE = "ONLINE";
    public static final String DEVICE_STATUS_OFFLINE = "OFFLINE";
    public static final String DEVICE_STATUS_FAULT = "FAULT";

    // Device Types
    public static final String DEVICE_TYPE_SOLAR_PANEL = "SOLAR_PANEL";
    public static final String DEVICE_TYPE_BATTERY = "BATTERY";
    public static final String DEVICE_TYPE_INVERTER = "INVERTER";

    // Date Format
    public static final String DATE_FORMAT_DEFAULT = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_FORMAT_SHORT = "yyyy-MM-dd";

    // Response Codes
    public static final int SUCCESS_CODE = 200;
    public static final int ERROR_CODE = 500;
    public static final int NOT_FOUND_CODE = 404;
    public static final int UNAUTHORIZED_CODE = 401;

    private Constants() {
        throw new UnsupportedOperationException("Cannot instantiate constants class");
    }
}
