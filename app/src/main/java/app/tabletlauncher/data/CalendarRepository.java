package app.tabletlauncher.data;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Reads today's remaining events from the on-device calendar provider (READ_CALENDAR). */
public final class CalendarRepository {
    public static final class Event {
        public final String title;
        public final long begin;
        public final long end;
        public final boolean allDay;
        public final String location;

        Event(String title, long begin, long end, boolean allDay, String location) {
            this.title = title;
            this.begin = begin;
            this.end = end;
            this.allDay = allDay;
            this.location = location;
        }
    }

    private CalendarRepository() {
    }

    /** Blocking query; invoke from a worker thread. Returns an empty list without permission. */
    public static List<Event> today(Context context, int limit) {
        List<Event> result = new ArrayList<>();
        try {
            long now = System.currentTimeMillis();
            Calendar start = Calendar.getInstance();
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);
            Calendar end = (Calendar) start.clone();
            end.add(Calendar.DAY_OF_YEAR, 1);
            long dayStart = start.getTimeInMillis();
            long dayEnd = end.getTimeInMillis();
            Uri uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                    .appendPath(Long.toString(dayStart))
                    .appendPath(Long.toString(dayEnd))
                    .build();
            String[] projection = new String[]{
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.END,
                    CalendarContract.Instances.ALL_DAY,
                    CalendarContract.Instances.EVENT_LOCATION
            };
            ContentResolver resolver = context.getContentResolver();
            try (Cursor cursor = resolver.query(uri, projection, null, null,
                    CalendarContract.Instances.BEGIN + " ASC")) {
                if (cursor != null) {
                    int titleIndex = cursor.getColumnIndex(CalendarContract.Instances.TITLE);
                    int beginIndex = cursor.getColumnIndex(CalendarContract.Instances.BEGIN);
                    int endIndex = cursor.getColumnIndex(CalendarContract.Instances.END);
                    int allDayIndex = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY);
                    int locationIndex = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION);
                    while (cursor.moveToNext() && result.size() < limit) {
                        long begin = beginIndex >= 0 ? cursor.getLong(beginIndex) : 0L;
                        long eventEnd = endIndex >= 0 ? cursor.getLong(endIndex) : begin;
                        if (eventEnd < now && eventEnd > 0) {
                            continue;
                        }
                        String title = titleIndex >= 0 ? cursor.getString(titleIndex) : null;
                        if (title == null || title.trim().isEmpty()) {
                            title = "Untitled event";
                        }
                        boolean allDay = allDayIndex >= 0 && cursor.getInt(allDayIndex) == 1;
                        String location = locationIndex >= 0 ? cursor.getString(locationIndex) : null;
                        result.add(new Event(title.trim(), begin, eventEnd, allDay, location));
                    }
                }
            }
        } catch (Exception ignored) {
            // Missing permission or provider: the widget shows its empty state.
        }
        return result;
    }
}
