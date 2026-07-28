package com.example.tasksinhandprototype.data;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
public class DateUtilities {
    //one day in milliseconds. probably WAY too granular for this, but w/e.
    public static final long DAY_MS = 24L * 60 * 60 * 1000;

    private DateUtilities() {}

    //sets time to 23:59 for end of day
    public static long endOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    //end of current day + however many days.
    public static long daysFromNow(int days) {
        return endOfToday() + days * DAY_MS;
    }

    //roll a due date forward until its at a future point in time.
    public static long nextOccurrence(long dueDate, int intervalDays, long now) {
        long intervalMs = Math.max(1, intervalDays) * DAY_MS;
        long next = dueDate + intervalMs;
        int guard = 0;
        //this is just here to stop an infinite loop. likely overkill for a test app.
        while (next <= now && guard < 10000) {
            next += intervalMs;
            guard++;
        }
        return next;
    }

    //changes a due soon filter pick to a hard cutoff time.
    public static long cutoffFor(int filterIndex) {
        switch (filterIndex) {
            case 0:  return endOfToday();
            case 1:  return daysFromNow(3);
            case 2:  return daysFromNow(7);
            case 3:  return daysFromNow(30);
            default: return daysFromNow(3);
        }
    }

    //string return for the due times.
    public static String formatDue(long millis) {
        long now = System.currentTimeMillis();
        long daysDiff = (truncateToDay(millis) - truncateToDay(now)) / DAY_MS;
        if (daysDiff == 0)  return "Today";
        if (daysDiff == 1)  return "Tomorrow";
        if (daysDiff == -1) return "Yesterday";
        if (daysDiff < 0)   return Math.abs(daysDiff) + " days overdue";
        if (daysDiff < 7)   return "In " + daysDiff + " days";
        return new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new java.util.Date(millis));
    }

    private static long truncateToDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
