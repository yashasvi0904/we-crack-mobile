package app.wecrack.study;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // the site talks to the home-screen widget through this plugin
        registerPlugin(WeCrackWidgetPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
