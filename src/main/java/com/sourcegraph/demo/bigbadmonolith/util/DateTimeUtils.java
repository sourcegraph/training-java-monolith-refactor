package com.sourcegraph.demo.bigbadmonolith.util;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.LocalDate;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Objects;

public class DateTimeUtils {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormat.forPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormat.forPattern("yyyy-MM-dd HH:mm");

    private static final DateTimeFormatter LEGACY_DATE_FORMATTER =
            DateTimeFormat.forPattern("MM/dd/yyyy");

    public static String formatDateLegacy(LocalDate date) {
        if (date == null) {
            return "";
        }

        return date.toString(DATE_FORMATTER);
    }

    public static String formatDateTimeVerbose(DateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }

        return dateTime.toString(DATE_TIME_FORMATTER);
    }

    public static java.util.Date convertToJavaUtilDate(DateTime jodaDateTime) {
        Objects.requireNonNull(jodaDateTime, "DateTime cannot be null");

        return new java.util.Date(jodaDateTime.getMillis());
    }

    public static Timestamp convertToTimestamp(DateTime dateTime) {
        Objects.requireNonNull(dateTime, "DateTime cannot be null");

        return new Timestamp(dateTime.getMillis());
    }

    public static Date convertToSqlDate(LocalDate localDate) {
        Objects.requireNonNull(localDate, "LocalDate cannot be null");

        return new Date(localDate.toDateTimeAtStartOfDay().getMillis());
    }

    public static boolean isWorkingDay(LocalDate date) {
        Objects.requireNonNull(date, "LocalDate cannot be null");

        int dayOfWeek = date.getDayOfWeek();
        return dayOfWeek >= 1 && dayOfWeek <= 5;
    }

    public static String formatForDisplay(DateTime dateTime) {
        Objects.requireNonNull(dateTime, "DateTime cannot be null");

        return dateTime.withZone(DateTimeZone.getDefault()).toString(LEGACY_DATE_FORMATTER);
    }

    public static LocalDate getCurrentDateAndLog() {
        LocalDate now = LocalDate.now();
        System.out.println("Current date requested: " + now);

        return now;
    }
}