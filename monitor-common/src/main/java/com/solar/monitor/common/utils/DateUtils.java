package com.solar.monitor.common.utils;

import org.apache.commons.lang3.time.DateFormatUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Date utility class
 * Contains methods that will have issues when upgrading to Java 17/21
 */
public class DateUtils {

    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * Format date to string
     * Uses SimpleDateFormat which has thread-safety issues
     * Should be replaced with DateTimeFormatter in Java 8+
     */
    public static String format(Date date) {
        return format(date, DEFAULT_PATTERN);
    }

    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        // Using Apache Commons Lang3 DateFormatUtils (deprecated in newer versions)
        return DateFormatUtils.format(date, pattern);
    }

    /**
     * Parse string to date
     * SimpleDateFormat is not thread-safe
     */
    public static Date parse(String dateStr) throws ParseException {
        return parse(dateStr, DEFAULT_PATTERN);
    }

    public static Date parse(String dateStr, String pattern) throws ParseException {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.parse(dateStr);
    }

    /**
     * Get current timestamp
     * Date API will be deprecated in favor of java.time in newer versions
     */
    public static Date now() {
        return new Date();
    }

    /**
     * Add days to date
     * Uses deprecated Date methods
     */
    @SuppressWarnings("deprecation")
    public static Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }
        Date newDate = new Date(date.getTime());
        newDate.setDate(newDate.getDate() + days);
        return newDate;
    }
}