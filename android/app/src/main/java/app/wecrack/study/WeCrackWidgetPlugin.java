package app.wecrack.study;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Bridge between the WeCrack site (running in the app's WebView) and the home-screen widget.
 * The site calls update() with the exam name, the exam date and today's study minutes; the widget redraws itself.
 */
@CapacitorPlugin(name = "WeCrackWidget")
public class WeCrackWidgetPlugin extends Plugin {

    @PluginMethod
    public void update(PluginCall call) {
        SharedPreferences.Editor e = WeCrackWidgetProvider.prefs(getContext()).edit();
        if (call.hasOption("exam")) e.putString("exam", call.getString("exam", ""));
        if (call.hasOption("examDate")) e.putString("examDate", call.getString("examDate", ""));
        if (call.hasOption("studiedTodayMin")) {
            e.putInt("studiedTodayMin", call.getInt("studiedTodayMin", 0));
            e.putString("studiedDay", WeCrackWidgetProvider.todayKey());
        }
        e.apply();
        WeCrackWidgetProvider.refreshAll(getContext());
        call.resolve();
    }

    /** Logging out: the widget must not keep showing someone's data. */
    @PluginMethod
    public void clear(PluginCall call) {
        WeCrackWidgetProvider.prefs(getContext()).edit().clear().apply();
        WeCrackWidgetProvider.refreshAll(getContext());
        call.resolve();
    }

    /** Asks Android to put the widget on the home screen (a prompt the person confirms). */
    @PluginMethod
    public void pin(PluginCall call) {
        JSObject out = new JSObject();
        Context c = getContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AppWidgetManager m = c.getSystemService(AppWidgetManager.class);
            if (m != null && m.isRequestPinAppWidgetSupported()) {
                boolean ok = m.requestPinAppWidget(new ComponentName(c, WeCrackWidgetProvider.class), null, null);
                out.put("requested", ok);
                call.resolve(out);
                return;
            }
        }
        out.put("requested", false);
        call.resolve(out);
    }
}
