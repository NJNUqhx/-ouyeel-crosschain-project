package com.ouyeel.bcp.cross.router.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;


public class DatetimeUtil {
    public static String getCurrentDatetime() {
        Instant nowInstant = Instant.ofEpochMilli(System.currentTimeMillis());

        // 转换为系统默认时区的 ZonedDateTime
        ZonedDateTime zdt = nowInstant.atZone(ZoneId.systemDefault());

        // 定义日期时间格式化模式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 格式化 ZonedDateTime 对象
        return zdt.format(formatter);
    }

    /**
     * 根据给定的时间戳返回对应的日期时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     *
     * @param timestamp 时间戳（毫秒数）
     * @return 对应的日期时间字符串
     */
    public static String getCurrentDatetime(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return zdt.format(formatter);
    }

    /**
     * 获取当前时间的时间戳（毫秒数）
     *
     * @return 当前时间的时间戳
     */
    public static long getCurrentTimestamp() {
        return Instant.now().toEpochMilli();
    }

    /**
     * 根据指定的日期时间字符串返回对应的时间戳（毫秒数）
     *
     * @param datetimeStr 日期时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     * @return 对应的时间戳
     * @throws IllegalArgumentException 如果日期时间字符串格式不正确
     */
    public static long getTimestamp(String datetimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime localDateTime = LocalDateTime.parse(datetimeStr, formatter);
        // 使用系统默认时区，而不是UTC
        ZonedDateTime zdt = localDateTime.atZone(ZoneId.systemDefault());
        return zdt.toInstant().toEpochMilli();
    }
}
