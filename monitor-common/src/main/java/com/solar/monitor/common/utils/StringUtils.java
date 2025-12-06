package com.solar.monitor.common.utils;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import java.util.List;

/**
 * String utility class
 * Heavily uses Guava methods that are deprecated or changed in newer versions
 */
public class StringUtils {

    /**
     * Check if string is null or empty
     * Guava's Strings.isNullOrEmpty() is deprecated
     */
    public static boolean isEmpty(String str) {
        return Strings.isNullOrEmpty(str);
    }

    /**
     * Pad string to the left
     * Guava's Strings.padStart() signature changed in newer versions
     */
    public static String padLeft(String str, int minLength, char padChar) {
        return Strings.padStart(str, minLength, padChar);
    }

    /**
     * Pad string to the right
     * Guava's Strings.padEnd() signature changed in newer versions
     */
    public static String padRight(String str, int minLength, char padChar) {
        return Strings.padEnd(str, minLength, padChar);
    }

    /**
     * Join strings with delimiter
     * Guava's Joiner usage pattern changed
     */
    public static String join(List<String> parts, String delimiter) {
        return Joiner.on(delimiter).skipNulls().join(parts);
    }

    /**
     * Split string by delimiter
     * Guava's Splitter usage might have compatibility issues
     */
    public static List<String> split(String str, String delimiter) {
        return Splitter.on(delimiter)
                .omitEmptyStrings()
                .trimResults()
                .splitToList(str);
    }

    /**
     * Repeat string n times
     * Guava's Strings.repeat() works but could use Java 11's String.repeat()
     */
    public static String repeat(String str, int count) {
        return Strings.repeat(str, count);
    }

    /**
     * Get common prefix of two strings
     * Guava's Strings.commonPrefix()
     */
    public static String commonPrefix(String a, String b) {
        return Strings.commonPrefix(a, b);
    }

    /**
     * Get common suffix of two strings
     * Guava's Strings.commonSuffix()
     */
    public static String commonSuffix(String a, String b) {
        return Strings.commonSuffix(a, b);
    }
}