package com.picapico.audioshare;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/**
 * 无障碍保活服务：本身不做任何事，仅利用无障碍进程的高优先级防止主进程被冻结/查杀。
 * 需要用户在系统设置-无障碍中手动开启。
 */
public class KeepAliveAccessibilityService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }
}
