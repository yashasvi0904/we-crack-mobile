package app.wecrack.study;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/** The countdown widget: days left until the exam, the exam date and today's study time. */
public class WeCrackWidgetProvider extends AppWidgetProvider {
    static final String PREFS = "wecrack_widget";
    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String todayKey() {
        Calendar n = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d", n.get(Calendar.YEAR), n.get(Calendar.MONTH) + 1, n.get(Calendar.DAY_OF_MONTH));
    }

    /** Calendar days from today to "YYYY-MM-DD" (0 on the day, negative after it), or Integer.MIN_VALUE if unusable. */
    static int daysLeft(String date) {
        if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}")) return Integer.MIN_VALUE;
        int y = Integer.parseInt(date.substring(0, 4));
        int m = Integer.parseInt(date.substring(5, 7));
        int d = Integer.parseInt(date.substring(8, 10));
        Calendar now = Calendar.getInstance();
        // noon on both days, so a daylight-saving change can't shift the count
        Calendar a = new GregorianCalendar(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), 12, 0);
        Calendar b = new GregorianCalendar(y, m - 1, d, 12, 0);
        return (int) Math.round((b.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0);
    }

    static String prettyDate(String date) {
        int m = Integer.parseInt(date.substring(5, 7));
        return Integer.parseInt(date.substring(8, 10)) + " " + MONTHS[m - 1] + " " + date.substring(0, 4);
    }

    static RemoteViews build(Context ctx) {
        SharedPreferences p = prefs(ctx);
        String exam = p.getString("exam", "");
        String date = p.getString("examDate", "");
        int days = daysLeft(date);
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_countdown);

        v.setTextViewText(R.id.widget_exam, exam.isEmpty() ? "WeCrack" : exam);
        if (days == Integer.MIN_VALUE) {
            v.setTextViewText(R.id.widget_number, "--");
            v.setTextViewText(R.id.widget_unit, "Open the app and set your exam date");
        } else if (days < 0) {
            v.setTextViewText(R.id.widget_number, "0");
            v.setTextViewText(R.id.widget_unit, "Exam date has passed");
        } else if (days == 0) {
            v.setTextViewText(R.id.widget_number, "Today");
            v.setTextViewText(R.id.widget_unit, "Exam day. You've got this.");
        } else {
            v.setTextViewText(R.id.widget_number, String.valueOf(days));
            v.setTextViewText(R.id.widget_unit, (days == 1 ? "day left" : "days left") + " · " + prettyDate(date));
        }

        int mins = todayKey().equals(p.getString("studiedDay", "")) ? p.getInt("studiedTodayMin", 0) : 0;
        v.setTextViewText(R.id.widget_study, mins <= 0 ? "No study yet today" : "Studied today " + (mins >= 60 ? (mins / 60) + "h " : "") + (mins % 60) + "m");

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        v.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(ctx, 0, new Intent(ctx, MainActivity.class), flags));
        return v;
    }

    static void refreshAll(Context ctx) {
        AppWidgetManager m = AppWidgetManager.getInstance(ctx);
        int[] ids = m.getAppWidgetIds(new ComponentName(ctx, WeCrackWidgetProvider.class));
        for (int id : ids) m.updateAppWidget(id, build(ctx));
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(ctx));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        // the number changes at midnight, or when the clock or time zone changes
        if (Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            refreshAll(ctx);
        }
    }
}
