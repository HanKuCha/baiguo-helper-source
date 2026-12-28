package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;


public final class LogMode {
    private static final int DEFAULT_MASK = 63;
    public static final int G_ADS = 1;
    public static final int G_CLEAN = 3;
    public static final int G_COUNT = 5;
    public static final int G_LAYOUT = 4;
    public static final int G_MISC = 0;
    public static final int G_SCAN = 2;
    private static final String KEY_ALL = "log_all";
    public static final String NAME = "LogMode";
    private static final String OLD_KEY = "log_mode";
    private static final String[] GROUP_KEYS = {"log_misc", "log_ads", "log_scan", "log_clean", "log_layout"};
    private static final String[] GROUP_NAMES = {"功能日志", "广告日志", "适配 / 扫描日志", "双击清屏日志", "运行布局日志"};
    private static final String[] GROUP_DESCS = {"其它功能：福袋 / 状态栏 / 画质 / VIP / 快捷入口 / DPI", "广告拦截链路（logcat + 广告日志文件 hgdj_ad.log）", "开屏扫描、适配结果、特征项定位", "双击清屏的挂载与命中", "控件清单 / 隐藏规则 / 清屏保留 / 预览浮窗"};
    private static volatile int sMask = -1;

    private LogMode() {
    }

    
    private static synchronized int load() {
        int i = sMask;
        if (i >= 0) {
            return i;
        }
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            boolean zContainsKey = all.containsKey(KEY_ALL);
            int i2 = 0;
            for (int i3 = 0; i3 < 5 && !zContainsKey; i3++) {
                if (all.containsKey(GROUP_KEYS[i3])) {
                    zContainsKey = true;
                }
            }
            if (zContainsKey) {
                int i4 = !ConfigIO.getBoolean(all, KEY_ALL, true) ? 62 : DEFAULT_MASK;
                while (i2 < 5) {
                    if (!ConfigIO.getBoolean(all, GROUP_KEYS[i2], true)) {
                        i4 &= ~(1 << (i2 + 1));
                    }
                    i2++;
                }
                i2 = i4;
            } else {
                String str = (String) all.get("log_mode");
                if (str != null) {
                    String strTrim = str.trim();
                    if (!"off".equals(strTrim)) {
                        if ("ads".equals(strTrim)) {
                            i2 = 5;
                        } else {
                            i2 = DEFAULT_MASK;
                        }
                    }
                } else {
                    i2 = DEFAULT_MASK;
                }
            }
            sMask = i2;
            return i2;
        } catch (Throwable th) {
            return DEFAULT_MASK;
        }
    }

    public static boolean enabled(int i) {
        int iLoad = load();
        if (i < 0 || i >= 5) {
            i = 0;
        }
        if (((1 << (i + 1)) & iLoad) == 0) {
            return false;
        }
        return true;
    }

    static boolean adLog() {
        return enabled(1);
    }

    static void setAll(boolean z) {
        try {
            ConfigIO.put(KEY_ALL, z);
        } catch (Throwable th) {
        }
        sMask = -1;
    }

    
    public static void setGroup(int i, boolean z) {
        if (i < 0 || i >= 5) {
            return;
        }
        try {
            ConfigIO.put(GROUP_KEYS[i], z);
        } catch (Throwable th) {
        }
        sMask = -1;
    }

    static String label() {
        int iLoad = load();
        if ((iLoad & 1) == 0) {
            return "关闭日志";
        }
        int i = 0;
        int i2 = 0;
        while (i < 5) {
            i++;
            if (((1 << i) & iLoad) != 0) {
                i2++;
            }
        }
        if (i2 == 5) {
            return "全部日志";
        }
        if (i2 == 0) {
            return "关闭日志";
        }
        return (i2 != 1 || (iLoad & 4) == 0) ? "自定义（" + i2 + "/5 组）" : "仅广告日志";
    }

    static void showPicker(Activity activity, Runnable runnable) {
        showPicker(activity, runnable, false);
    }

    
    static void showPicker(final Activity activity, final Runnable runnable, final boolean z) {
        int i = 1;
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        try {
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 12.0f));
            linearLayout.addView(Ui.header(activity, "调试设置", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            int iLoad = load();
            Switch switchAddSwitchRow = addSwitchRow(activity, linearLayoutMacCard, z, "记录全部日志", "关掉 = 下面各组一起静音（各组自己的设置会保留）", (iLoad & 1) != 0);
            linearLayoutMacCard.addView(Ui.macHair(activity));
            int i2 = 5;
            Switch[] switchArr = new Switch[5];
            int i3 = 0;
            while (i3 < i2) {
                String str = GROUP_NAMES[i3];
                String str2 = GROUP_DESCS[i3];
                int i4 = i3 + 1;
                int i5 = ((i << i4) & iLoad) != 0 ? i : 0;
                final int i6 = i3;
                Switch[] switchArr2 = switchArr;
                int i7 = i2;
                Switch r20 = switchAddSwitchRow;
                Switch switchAddSwitchRow2 = addSwitchRow(activity, linearLayoutMacCard, z, str, str2, i5);
                switchAddSwitchRow2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda2
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                        LogMode.setGroup(i6, z2);
                    }
                });
                switchArr2[i6] = switchAddSwitchRow2;
                if (i6 != 4) {
                    linearLayoutMacCard.addView(Ui.macHair(activity));
                }
                switchArr = switchArr2;
                i2 = i7;
                i3 = i4;
                switchAddSwitchRow = r20;
                i = 1;
            }
            final Switch[] switchArr3 = switchArr;
            linearLayoutMacCard.addView(Ui.macHair(activity));
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 10.0f));
            LinearLayout linearLayout3 = new LinearLayout(activity);
            linearLayout3.setOrientation(1);
            linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout3.addView(Ui.text(activity, "适配详情信息", 15.5f, -15658732));
            TextView textViewText = Ui.text(activity, "逐个特征项：类名 + （动态 / 已知名 / 兜底）", 12.5f, -7434605);
            textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout3.addView(textViewText);
            linearLayout2.addView(linearLayout3);
            linearLayout2.addView(Ui.text(activity, "›", 19.0f, -7434605));
            Ui.clickDeep(linearLayout2, new View.OnClickListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ClassScanner.showDetail(activity);
                }
            });
            linearLayoutMacCard.addView(linearLayout2);
            linearLayout.addView(linearLayoutMacCard);
            switchAddSwitchRow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda4
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    LogMode.lambda$showPicker$3(switchArr3, activity, compoundButton, z2);
                }
            });
            TextView textViewText2 = Ui.text(activity, "广告日志文件：" + RemoveFeedVideoAds.logPath() + "\n关键日志（不受开关影响，排查用）：" + RemoveFeedVideoAds.coreLogPath() + "\n模块日志在 logcat，TAG「" + Config.TAG + "」。改完立即生效。", 12.5f, -7434605);
            textViewText2.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
            linearLayout.addView(textViewText2);
            LinearLayout linearLayout4 = new LinearLayout(activity);
            linearLayout4.setOrientation(0);
            linearLayout4.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
            TextView textViewMacBtn = Ui.macBtn(activity, "清理日志", false);
            textViewMacBtn.setTextColor(-50384);
            textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LogMode.confirmClear(activity, z);
                }
            });
            linearLayout4.addView(textViewMacBtn);
            TextView textViewMacBtn2 = Ui.macBtn(activity, "完成", true);
            textViewMacBtn2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LogMode.lambda$showPicker$5(alertDialogArr, runnable, view);
                }
            });
            linearLayout4.addView(textViewMacBtn2);
            linearLayout.addView(linearLayout4);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            alertDialogArr[0] = alertDialogCreate;
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th) {
            HookKit.log("LogMode: 调试设置窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showPicker$3(Switch[] switchArr, Activity activity, CompoundButton compoundButton, boolean z) {
        setAll(z);
        for (final int i = 0; i < 5; i++) {
            setGroup(i, z);
            Switch r1 = switchArr[i];
            if (r1 != null) {
                r1.setOnCheckedChangeListener(null);
                r1.setChecked(z);
                r1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda7
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public final void onCheckedChanged(CompoundButton compoundButton2, boolean z2) {
                        LogMode.setGroup(i, z2);
                    }
                });
            }
        }
        Toast.makeText(activity, z ? "日志记录已全部开启" : "日志记录已全部关闭", 0).show();
    }

    static /* synthetic */ void lambda$showPicker$5(AlertDialog[] alertDialogArr, Runnable runnable, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    private static void clearLogs(Activity activity) {
        String str;
        try {
            File file = new File(RemoveFeedVideoAds.logPath());
            long length = file.exists() ? file.length() : 0L;
            if (!file.exists()) {
                Toast.makeText(activity, "日志文件不存在（还没写过）", 0).show();
                return;
            }
            if (file.delete()) {
                str = "已清空日志" + (length > 0 ? "（" + (length / 1024) + " KB）" : Config.SPONSOR_CODE);
            } else {
                str = "清空失败（文件被占用？）";
            }
            Toast.makeText(activity, str, 0).show();
        } catch (Throwable th) {
            Toast.makeText(activity, "清空失败：" + th, 0).show();
        }
    }

    
    public static void confirmClear(final Activity activity, boolean z) {
        try {
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 14.0f), Ui.dp(activity, 10.0f));
            linearLayout.addView(Ui.header(activity, "清理日志", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            TextView textViewText = Ui.text(activity, "清空广告日志文件 hgdj_ad.log（下次写日志时自动重新创建）。\n「双击清屏 / 运行布局 / 功能日志」走的是 logcat，不落文件，模块内无法清理。", 12.5f, -12829629);
            textViewText.setPadding(Ui.dp(activity, 6.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 6.0f), Ui.dp(activity, 9.0f));
            linearLayoutMacCard.addView(textViewText);
            linearLayout.addView(linearLayoutMacCard);
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
            TextView textViewMacBtn = Ui.macBtn(activity, "取消", false);
            textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LogMode.lambda$confirmClear$6(alertDialogArr, view);
                }
            });
            linearLayout2.addView(textViewMacBtn);
            TextView textViewMacBtn2 = Ui.macBtn(activity, "清理", false);
            textViewMacBtn2.setTextColor(-50384);
            textViewMacBtn2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.LogMode$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LogMode.lambda$confirmClear$7(alertDialogArr, activity, view);
                }
            });
            linearLayout2.addView(textViewMacBtn2);
            linearLayout.addView(linearLayout2);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            final AlertDialog[] alertDialogArr = {alertDialogCreate};
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th) {
            HookKit.log("LogMode: 清理确认窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$confirmClear$6(AlertDialog[] alertDialogArr, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    static /* synthetic */ void lambda$confirmClear$7(AlertDialog[] alertDialogArr, Activity activity, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        clearLogs(activity);
    }

    private static Switch addSwitchRow(Activity activity, LinearLayout linearLayout, boolean z, String str, String str2, boolean z2) {
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f));
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(1);
        linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(Ui.text(activity, str, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str2, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout3.addView(textViewText);
        linearLayout2.addView(linearLayout3);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(z2);
        linearLayout2.addView(iosSwitch);
        linearLayout.addView(linearLayout2);
        return iosSwitch;
    }
}
