package com.picapico.audioshare;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;

/**
 * 1 像素保活 Activity：以近乎不可见的窗口提升进程优先级，对抗厂商系统的后台冻结/查杀。
 * 由 ScreenReceiver 在息屏时关闭、亮屏时重新拉起（需用户在设置中开启）。
 */
public class KeepAliveActivity extends Activity {
    private static WeakReference<KeepAliveActivity> sInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sInstance = new WeakReference<>(this);
        Window window = getWindow();
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = 1;
        params.height = 1;
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 0;
        params.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        window.setAttributes(params);
    }

    public static void close() {
        KeepAliveActivity activity = sInstance != null ? sInstance.get() : null;
        if (activity != null) {
            activity.finish();
        }
        sInstance = null;
    }
}
