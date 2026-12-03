package com.picapico.audioshare;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.content.res.Configuration;
import android.graphics.Color;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "AudioShare";
    private TcpService tcpService = null;
    private boolean isBound = false;
    private TextView ipAddress;
    private SwitchCompat managerSwitch;
    private TextView managerText;
    private String versionName;
    private SwitchCompat connectionSwitch;
    private TextView connectionText;
    private final TcpService.MessageListener messageListener = () -> {
        setConnectionStatus();
        setListenStatus();
    };

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            TcpService.TcpBinder binder = (TcpService.TcpBinder) service;
            tcpService = binder.getService();
            tcpService.setAudioManager((AudioManager) getSystemService(Context.AUDIO_SERVICE));
            tcpService.setVersionName(versionName);
            tcpService.setMessageListener(messageListener);
            isBound = true;
            setConnectionStatus();
            setListenStatus();
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setStatusBarTransparent();
        setVersionName();
        ipAddress = findViewById(R.id.ipAddress);
        managerSwitch = findViewById(R.id.managerSwitch);
        managerText = findViewById(R.id.managerText);
        connectionSwitch = findViewById(R.id.connectionSwitch);
        connectionText = findViewById(R.id.connectionText);
        Intent intent = new Intent(this, TcpService.class);
        startService(intent);
        bindService(intent, connection, Context.BIND_AUTO_CREATE);
        managerText.setOnClickListener(this::onManagerClick);
        findViewById(R.id.imageView).setOnClickListener(this::onManagerClick);
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.INTERNET,
                Manifest.permission.ACCESS_NETWORK_STATE,
                Manifest.permission.ACCESS_WIFI_STATE
        }, 1);
        managerSwitch.setOnClickListener(this::onHttpServerRunningChanged);
        findViewById(R.id.buttonSettings).setOnClickListener(v -> showSettingsDialog());
    }

    @SuppressLint("NonConstantResourceId")
    private void showSettingsDialog() {
        View content = getLayoutInflater().inflate(R.layout.dialog_settings, null);
        androidx.appcompat.widget.SwitchCompat switch1px = content.findViewById(R.id.switch1px);
        android.widget.Button btnAccessibility = content.findViewById(R.id.buttonAccessibility);
        android.widget.Button btnRoot = content.findViewById(R.id.buttonRoot);
        android.widget.Button btnBattery = content.findViewById(R.id.buttonBattery);
        android.widget.EditText editAudioPort = content.findViewById(R.id.editAudioPort);
        android.widget.EditText editHttpPort = content.findViewById(R.id.editHttpPort);
        android.widget.Button btnApplyPorts = content.findViewById(R.id.buttonApplyPorts);

        SharedPreferences prefs = getSharedPreferences("app", Context.MODE_PRIVATE);
        switch1px.setChecked(prefs.getBoolean("keep-alive-1px", false));
        editAudioPort.setText(String.valueOf(prefs.getInt("audio-port", 8088)));
        editHttpPort.setText(String.valueOf(prefs.getInt("http-port", 8080)));

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.settings)
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        switch1px.setOnCheckedChangeListener((b, checked) -> {
            prefs.edit().putBoolean("keep-alive-1px", checked).apply();
            if (checked) {
                Intent intent = new Intent(this, KeepAliveActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else {
                KeepAliveActivity.close();
            }
        });

        btnAccessibility.setOnClickListener(v -> {
            if (isAccessibilityEnabled()) {
                Toast.makeText(this, R.string.connected, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.accessibility_not_enabled, Toast.LENGTH_LONG).show();
            }
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Exception ignored) {
            }
        });

        btnRoot.setOnClickListener(v -> runRootKeepAlive(prefs));

        btnBattery.setOnClickListener(v -> {
            // ColorOS/氧OS 深链直达本应用的"耗电行为控制"页（参数经逆向 PowerUsageModelActivity 验证）
            Intent oplusAppIntent = new Intent();
            oplusAppIntent.setComponent(new ComponentName("com.oplus.battery",
                    "com.oplus.powermanager.fuelgaue.PowerControlActivity"));
            oplusAppIntent.putExtra("title", getAppLabel());
            oplusAppIntent.putExtra("pkgName", getPackageName());
            oplusAppIntent.putExtra("callingSource", -1);
            oplusAppIntent.putExtra("drainType", "APP");
            oplusAppIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            try {
                startActivity(oplusAppIntent);
                return;
            } catch (Exception ignored) {
            }
            // 该页面在部分系统上未导出，普通应用无法直接拉起；有 root 时借 su am start 绕过
            new Thread(() -> {
                boolean viaSu = startPowerControlViaSu();
                runOnUiThread(() -> {
                    if (viaSu) return;
                    // 退回 ColorOS 应用耗电管理列表页（已导出）
                    Intent oplusIntent = new Intent("oplus.intent.action.power_control");
                    oplusIntent.setComponent(new ComponentName("com.oplus.battery",
                            "com.oplus.powermanager.fuelgaue.PowerUsageModelActivity"));
                    oplusIntent.addCategory("oplus.intent.category.START_FROM_SETTINGS_MAIN_PAGE");
                    try {
                        startActivity(oplusIntent);
                        return;
                    } catch (Exception ignored) {
                    }
                    // 其他系统：有 root 直接落地"不限制"策略，无 root 打开应用详情页手动设置
                    boolean rooted = tryApplyBatteryUnrestricted(prefs);
                    runOnUiThread(() -> {
                        if (rooted) {
                            Toast.makeText(this, R.string.battery_applied, Toast.LENGTH_SHORT).show();
                        } else {
                            try {
                                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:" + getPackageName())));
                            } catch (Exception ignored) {
                            }
                        }
                    });
                });
            }).start();
        });

        btnApplyPorts.setOnClickListener(v -> {
            int audioPort = parsePort(editAudioPort.getText().toString());
            int httpPort = parsePort(editHttpPort.getText().toString());
            if (audioPort <= 0 || httpPort <= 0) {
                Toast.makeText(this, R.string.port_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putInt("audio-port", audioPort).putInt("http-port", httpPort).apply();
            dialog.dismiss();
            Intent service = new Intent(this, TcpService.class);
            service.setAction(TcpService.ACTION_REBIND_PORTS);
            startService(service);
        });

        dialog.show();
    }

    private String getAppLabel() {
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationInfo(getPackageName(), 0).loadLabel(pm).toString();
        } catch (Exception e) {
            return getString(R.string.app_name);
        }
    }

    /**
     * 通过 su am start 拉起未导出的 ColorOS 单应用耗电授权页。
     * 成功标志：am 输出 "Starting:" 且退出码为 0、无 Error/Exception。
     */
    private boolean startPowerControlViaSu() {
        String cmd = "am start -n com.oplus.battery/com.oplus.powermanager.fuelgaue.PowerControlActivity"
                + " --es title \"" + getAppLabel() + "\""
                + " --es pkgName " + getPackageName()
                + " --ei callingSource -1 --es drainType APP";
        try {
            Process process = Runtime.getRuntime().exec("su");
            java.io.DataOutputStream os = new java.io.DataOutputStream(process.getOutputStream());
            os.write((cmd + "\nexit\n").getBytes("UTF-8"));
            os.flush();
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream(), "UTF-8"));
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line).append('\n');
            }
            int exit = process.waitFor();
            String result = out.toString();
            return exit == 0 && result.contains("Starting:")
                    && !result.contains("Error") && !result.contains("Exception");
        } catch (Exception e) {
            return false;
        }
    }

    private static int parsePort(String text) {
        try {
            int port = Integer.parseInt(text.trim());
            return (port >= 1024 && port <= 65535) ? port : -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private boolean isAccessibilityEnabled() {
        try {
            String enabled = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            return enabled != null && enabled.contains(getPackageName() + "/" + KeepAliveAccessibilityService.class.getName());
        } catch (Exception e) {
            return false;
        }
    }

    private void runRootKeepAlive(SharedPreferences prefs) {
        new Thread(() -> {
            String pkg = getPackageName();
            String[] cmds = {
                    "dumpsys deviceidle whitelist +" + pkg,
                    "am set-standby-bucket " + pkg + " 10",
                    "cmd appops set " + pkg + " RUN_ANY_IN_BACKGROUND allow"
            };
            boolean ok = true;
            String error = "";
            try {
                Process process = Runtime.getRuntime().exec("su");
                java.io.DataOutputStream os = new java.io.DataOutputStream(process.getOutputStream());
                for (String cmd : cmds) {
                    os.writeBytes(cmd + "\n");
                }
                os.writeBytes("exit\n");
                os.flush();
                int exit = process.waitFor();
                ok = exit == 0;
            } catch (Exception e) {
                ok = false;
                error = e.getMessage() == null ? "" : e.getMessage();
            }
            final boolean success = ok;
            final String err = error;
            runOnUiThread(() -> {
                if (success) {
                    prefs.edit().putBoolean("root-keepalive", true).apply();
                    Toast.makeText(this, R.string.connected, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, getString(R.string.keepalive_root) + " ✗ " + err,
                            Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    /**
     * 有 root 时直接落地"电池优化=不限制"策略（ColorOS 上 ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
     * 常被静默拦截，且系统电池优化列表页为空白，无法手动操作）。
     * 无 root 时返回 false，由调用方打开应用详情页让用户手动设置。
     */
    private boolean tryApplyBatteryUnrestricted(SharedPreferences prefs) {
        String pkg = getPackageName();
        String[] cmds = {
                "dumpsys deviceidle whitelist +" + pkg,
                "am set-standby-bucket " + pkg + " 10",
                "cmd appops set " + pkg + " RUN_ANY_IN_BACKGROUND allow"
        };
        try {
            Process process = Runtime.getRuntime().exec("su");
            java.io.DataOutputStream os = new java.io.DataOutputStream(process.getOutputStream());
            for (String cmd : cmds) {
                os.writeBytes(cmd + "\n");
            }
            os.writeBytes("exit\n");
            os.flush();
            int exit = process.waitFor();
            boolean ok = exit == 0;
            if (ok) {
                prefs.edit().putBoolean("battery-unrestricted", true).apply();
            }
            return ok;
        } catch (Exception e) {
            return false;
        }
    }

    private void onHttpServerRunningChanged(View v) {
        if(tcpService == null) return;
        tcpService.setHttpRunning(managerSwitch.isChecked());
    }

    private void onManagerClick(View e){
        try {
            Uri uri = Uri.parse(managerText.getText().toString());
            if(uri.isAbsolute()){
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(intent);
            }
        }catch (Exception ignore){}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }
    @SuppressLint("SetTextI18n")
    private void setVersionName(){
        PackageManager packageManager = getPackageManager();
        String packageName = getPackageName();
        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            TextView versionName = findViewById(R.id.versionName);
            versionName.setText(packageInfo.versionName+"\n\n");
            this.versionName = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "set version error: " + e);
        }
    }

    private void setConnectionStatus(){
        if(tcpService == null) return;
        runOnUiThread(() -> {
            boolean playing = tcpService.getPlaying();
            connectionText.setText(playing ? R.string.connected : R.string.unconnected);
            connectionSwitch.setChecked(playing);
        });
    }

    @SuppressLint("SetTextI18n")
    private void setListenStatus(){
        if(tcpService == null) return;
        runOnUiThread(() -> {
            int port = tcpService.getListenPort();
            int httpPort = tcpService.getHttpPort();
            StringBuilder sb = new StringBuilder();
            List<InetAddress> ips = NetworkUtils.getAllInetAddress();
            String ipv4 = "";
            if(ips.isEmpty()){
                ipv4 = NetworkUtils.getIpAddress(this);
                sb.append(ipv4).append(":").append(port).append("\n");
            }else {
                for (InetAddress ip: ips) {
                    String address = ip.getHostAddress();
                    if(ip instanceof Inet6Address) {
                        address = "[" + address + "]";
                    }else {
                        ipv4 = address;
                    }
                    sb.append(address).append(":").append(port).append("\n");
                }
            }
            ipAddress.setText(sb.toString().trim());
            if(ipv4 == null || ipv4.isEmpty()) ipv4 = "127.0.0.1";
            String httpAddress = "http://" + ipv4;
            if(httpPort != 80){
                httpAddress += ":" + httpPort;
            }
            if(tcpService.getHttpRunning()){
                managerText.setText(httpAddress);
                managerSwitch.setChecked(true);
            }else {
                managerText.setText(R.string.musiche_closed);
                managerSwitch.setChecked(false);
            }
        });
    }

    private void setStatusBarTransparent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        }
        setAndroidNativeLightStatusBar();
    }

    private void setAndroidNativeLightStatusBar() {
        boolean dark = isDarkMode();
        View decor = this.getWindow().getDecorView();
        if (!dark) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        } else {
            decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    private boolean isDarkMode(){
        int nightModeFlags = getResources().getConfiguration().uiMode &
                        Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }
}