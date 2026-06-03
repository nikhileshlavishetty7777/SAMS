package com.sams.attendance.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    public static String today() {
        return new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault())
                .format(new Date());
    }

    public static String displayDate(String rawDate) {
        try {
            Date d = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(rawDate);
            if (d != null)
                return new SimpleDateFormat(Constants.DISPLAY_DATE_FORMAT, Locale.getDefault()).format(d);
        } catch (ParseException ignored) {}
        return rawDate;
    }

    public static String monthLabel(String rawDate) {
        try {
            Date d = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(rawDate);
            if (d != null)
                return new SimpleDateFormat(Constants.MONTH_FORMAT, Locale.getDefault()).format(d);
        } catch (ParseException ignored) {}
        return rawDate.substring(0, 7);
    }

    public static String dayOfWeek(String rawDate) {
        try {
            Date d = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(rawDate);
            if (d != null)
                return new SimpleDateFormat("EEEE", Locale.getDefault()).format(d);
        } catch (ParseException ignored) {}
        return "";
    }

    /** Returns "yyyy-MM-dd" for N days ago (negative = future). */
    public static String daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String currentMonthKey() {
        return new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
    }

    public static boolean isToday(String rawDate) {
        return today().equals(rawDate);
    }

    public static boolean isFuture(String rawDate) {
        try {
            Date d = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(rawDate);
            return d != null && d.after(new Date());
        } catch (ParseException ignored) {}
        return false;
    }

    public static long toMillis(String rawDate) {
        try {
            Date d = new SimpleDateFormat(Constants.DATE_FORMAT, Locale.getDefault()).parse(rawDate);
            return d != null ? d.getTime() : 0;
        } catch (ParseException ignored) {}
        return 0;
    }
}
