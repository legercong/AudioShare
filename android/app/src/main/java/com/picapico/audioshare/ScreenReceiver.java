package com.picapico.audioshare;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * 监听亮/息屏广播，配合 1 像素保活：息屏时关闭像素窗口避免耗电，亮屏时重新拉起。
 * 同时用于在亮屏后确保 TcpService 处于运行状态。
 */
public class ScreenReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        SharedPreferences prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE);
        if (Intent.ACTION_SCREEN_ON.equals(action)) {
            Intent service = new Intent(context, TcpService.class);
            context.startService(service);
            if (prefs.getBoolean("keep-alive-1px", false)) {
                Intent activity = new Intent(context, KeepAliveActivity.class);
                activity.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(activity);
            }
        } else if (Intent.ACTION_SCREEN_OFF.equals(action)) {
            if (prefs.getBoolean("keep-alive-1px", false)) {
                KeepAliveActivity.close();
            }
        }
    }
}
