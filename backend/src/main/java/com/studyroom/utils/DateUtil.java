package com.studyroom.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期时间工具类
 * 提供全局统一的日期时间格式化方法
 */
public class DateUtil {

    /** 日期时间格式：yyyy-MM-dd HH:mm:ss */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式：yyyy-MM-dd */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 时间格式：HH:mm:ss */
    public static final String TIME_PATTERN = "HH:mm:ss";

    /** 时间格式（不含秒）：HH:mm */
    public static final String TIME_SHORT_PATTERN = "HH:mm";

    /** 日期时间格式化器 */
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DATETIME_PATTERN);

    /** 日期格式化器 */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    /** 时间格式化器 */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(TIME_PATTERN);

    /** 短时间格式化器 */
    private static final DateTimeFormatter TIME_SHORT_FORMATTER = DateTimeFormatter.ofPattern(TIME_SHORT_PATTERN);

    /**
     * 格式化日期时间为字符串
     * @param dateTime 日期时间对象
     * @return 格式化后的字符串 yyyy-MM-dd HH:mm:ss
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * 格式化日期为字符串
     * @param date 日期对象
     * @return 格式化后的字符串 yyyy-MM-dd
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(DATE_FORMATTER);
    }

    /**
     * 格式化时间为字符串
     * @param time 时间对象
     * @return 格式化后的字符串 HH:mm:ss
     */
    public static String formatTime(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_FORMATTER);
    }

    /**
     * 格式化时间为短字符串（不含秒）
     * @param time 时间对象
     * @return 格式化后的字符串 HH:mm
     */
    public static String formatTimeShort(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_SHORT_FORMATTER);
    }

    /**
     * 解析日期时间字符串为LocalDateTime对象
     * @param text 日期时间字符串
     * @return LocalDateTime对象
     */
    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(text, DATETIME_FORMATTER);
    }

    /**
     * 解析日期字符串为LocalDate对象
     * @param text 日期字符串
     * @return LocalDate对象
     */
    public static LocalDate parseDate(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        return LocalDate.parse(text, DATE_FORMATTER);
    }

    /**
     * 解析时间字符串为LocalTime对象
     * @param text 时间字符串
     * @return LocalTime对象
     */
    public static LocalTime parseTime(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(text, TIME_FORMATTER);
        } catch (Exception e) {
            return LocalTime.parse(text, TIME_SHORT_FORMATTER);
        }
    }

    /**
     * 获取当前日期时间
     * @return 当前日期时间
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    /**
     * 获取当前日期
     * @return 当前日期
     */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /**
     * 获取当前日期时间格式化字符串
     * @return 格式化后的当前日期时间字符串
     */
    public static String nowStr() {
        return formatDateTime(LocalDateTime.now());
    }
}
