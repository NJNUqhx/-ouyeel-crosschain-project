package com.ouyeel.bcp.cross.evidence.utils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class DatetimeUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final long VALID_DURATION_MINUTES = 5;

    public static String getCurrentDatetime() {
        Instant nowInstant = Instant.ofEpochMilli(System.currentTimeMillis() - 1000);

        // 转换为系统默认时区的 ZonedDateTime
        ZonedDateTime zdt = nowInstant.atZone(ZoneId.systemDefault());

        // 定义日期时间格式化模式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 格式化 ZonedDateTime 对象
        return zdt.format(formatter);
    }

    /**
     * 校验字符串是否为标准格式的日期时间（yyyy-MM-dd HH:mm:ss）
     * @param dateTimeStr 待校验的字符串
     * @return true=格式正确, false=格式错误
     */
    public static boolean isStandardDateTime(String dateTimeStr) {
        try {
            LocalDateTime.parse(dateTimeStr, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * 检测字符串表示的时间是否在当前时间前 5 分钟内，并且格式正确
     * @param dateTimeStr 待检测的日期时间字符串
     * @return true=格式正确且在 5 分钟内, false=格式错误或超出 5 分钟
     */
    public static boolean isWithinValidMinutes(String dateTimeStr) {
        try {
            // 解析字符串为 LocalDateTime
            LocalDateTime inputTime = LocalDateTime.parse(dateTimeStr, FORMATTER);

            // 获取当前时间（系统默认时区）
            LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());

            // 计算 5 分钟前的时间
            LocalDateTime fiveMinutesAgo = now.minusMinutes(VALID_DURATION_MINUTES);

            // 检查 inputTime 是否在 [fiveMinutesAgo, now] 范围内
            return !inputTime.isBefore(fiveMinutesAgo) && !inputTime.isAfter(now);
        } catch (Exception e) {
            return false; // 解析失败或其他异常
        }
    }

    public static String getCurrentDatetime(long secondsToAdd) {
        // 获取当前时间戳
        Instant nowInstant = Instant.ofEpochMilli(System.currentTimeMillis());

        // 增加指定秒数
        Instant futureInstant = nowInstant.plusSeconds(secondsToAdd);

        // 转换为系统默认时区的 ZonedDateTime
        ZonedDateTime zdt = futureInstant.atZone(ZoneId.systemDefault());

        // 定义日期时间格式化模式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 格式化 ZonedDateTime 对象
        return zdt.format(formatter);
    }
    public static String getCurrentDatetimeWithMin(long secondsToMin) {
        // 获取当前时间戳
        Instant nowInstant = Instant.ofEpochMilli(System.currentTimeMillis());

        // 增加指定秒数
        Instant futureInstant = nowInstant.minusSeconds(secondsToMin);

        // 转换为系统默认时区的 ZonedDateTime
        ZonedDateTime zdt = futureInstant.atZone(ZoneId.systemDefault());

        // 定义日期时间格式化模式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 格式化 ZonedDateTime 对象
        return zdt.format(formatter);
    }
    public static boolean isTimeReached(String time) {
        LocalDateTime inputTime = LocalDateTime.parse(time, FORMATTER);
        LocalDateTime now = LocalDateTime.now();
        return inputTime.isBefore(now);
    }

    public static long calculateSecondsBetween(String startTime, String endTime) throws DateTimeParseException, IllegalArgumentException {
        // 使用定义好的日期时间格式化模式解析传入的时间字符串
        LocalDateTime startDateTime = LocalDateTime.parse(startTime, FORMATTER);
        LocalDateTime endDateTime = LocalDateTime.parse(endTime, FORMATTER);

        // 将LocalDateTime对象转换为Instant对象以便计算秒数差
        // 注意：这里使用系统默认时区进行转换
        Instant startInstant = startDateTime.atZone(ZoneId.systemDefault()).toInstant();
        Instant endInstant = endDateTime.atZone(ZoneId.systemDefault()).toInstant();

        // 计算两个Instant对象之间的秒数差
        return endInstant.getEpochSecond() - startInstant.getEpochSecond();
    }

}
