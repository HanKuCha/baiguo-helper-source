package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.InputStream;
import java.util.Map;


public class SettingsActivity extends Activity {
    private static boolean sAutoJumped;
    private Map<String, String> conf;
    private LinearLayout pageRoot;
    private ScrollView pageScroll;
    private LinearLayout switchBox;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(-855305);
        LinearLayout linearLayoutPage = Ui.page(this);
        scrollView.addView(linearLayoutPage);
        this.pageScroll = scrollView;
        this.pageRoot = linearLayoutPage;
        linearLayoutPage.addView(buildHeader());
        linearLayoutPage.addView(buildActivationCard());
        linearLayoutPage.addView(buildQuickLaunchCard());
        linearLayoutPage.addView(buildAdapterCard());
        linearLayoutPage.addView(buildSwitchesCard());
        linearLayoutPage.addView(buildSpeedCard());
        linearLayoutPage.addView(buildDpiCard());
        linearLayoutPage.addView(buildRemainderSwitchesCard());
        linearLayoutPage.addView(buildHotfixCard());
        linearLayoutPage.addView(buildDebugCard());
        linearLayoutPage.addView(buildActionsCard());
        linearLayoutPage.addView(buildSponsorCard());
        linearLayoutPage.addView(buildHelpCard());
        setContentView(scrollView);
        reload();
        if (!hasAllFilesAccess() && !sAutoJumped) {
            sAutoJumped = true;
            linearLayoutPage.postDelayed(new Runnable() { // from class: com.hgdj.mod.SettingsActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        SettingsActivity.this.openAllFilesSettings();
                    } catch (Throwable th) {
                    }
                }
            }, 600L);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        reload();
        rebuildPage();
    }

    private void rebuildPage() {
        LinearLayout linearLayout = this.pageRoot;
        if (linearLayout == null) {
            return;
        }
        try {
            linearLayout.removeAllViews();
            this.switchBox = null;
            this.pageRoot.addView(buildHeader());
            this.pageRoot.addView(buildActivationCard());
            this.pageRoot.addView(buildQuickLaunchCard());
            this.pageRoot.addView(buildAdapterCard());
            this.pageRoot.addView(buildSwitchesCard());
            this.pageRoot.addView(buildSpeedCard());
            this.pageRoot.addView(buildDpiCard());
            this.pageRoot.addView(buildRemainderSwitchesCard());
            this.pageRoot.addView(buildHotfixCard());
            this.pageRoot.addView(buildDebugCard());
            this.pageRoot.addView(buildActionsCard());
            this.pageRoot.addView(buildSponsorCard());
            this.pageRoot.addView(buildHelpCard());
        } catch (Throwable th) {
            HookKit.log("SettingsActivity: 重建页面失败 " + th);
        }
    }

    private void reload() {
        this.conf = ConfigIO.readAll();
    }

    private View buildHeader() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Ui.dp(this, 4.0f), 0, Ui.dp(this, 4.0f), Ui.dp(this, 14.0f));
        TextView textViewText = Ui.text(this, Config.TAG, 30.0f, -15658732);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textViewText);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(0, Ui.dp(this, 10.0f), 0, 0);
        boolean zHasAllFilesAccess = hasAllFilesAccess();
        linearLayout2.addView(Ui.chip(this, zHasAllFilesAccess ? "权限已授予" : "权限未授予", zHasAllFilesAccess ? -16745729 : -50384));
        addSpace(linearLayout2, 8);
        linearLayout2.addView(Ui.chip(this, "v4.9", -12829629));
        linearLayout.addView(linearLayout2);
        if (!zHasAllFilesAccess) {
            TextView textViewText2 = Ui.text(this, "未授予「所有文件访问权限」：本页将自动跳转设置页，请手动开启。", 12.0f, -50384);
            textViewText2.setPadding(0, Ui.dp(this, 6.0f), 0, 0);
            linearLayout.addView(textViewText2);
        }
        return linearLayout;
    }

    private void addSpace(LinearLayout linearLayout, int i) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, i), Ui.dp(this, 1.0f)));
        linearLayout.addView(view);
    }

    private View buildActivationCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "食用方法"));
        linearLayoutMacCard.addView(darkLine("① 勾好作用域、装好本模块"));
        linearLayoutMacCard.addView(darkLine("② 点下方「启动红果」→ 同意协议 → 等适配完成"));
        linearLayoutMacCard.addView(darkLine("③ 想开的功能在这里打开（默认只开了必需项）"));
        linearLayoutMacCard.addView(darkLine("④ 改完强停红果重开即生效"));
        return linearLayoutMacCard;
    }

    private TextView darkLine(String str) {
        TextView textViewText = Ui.text(this, str, 12.5f, -12829629);
        textViewText.setPadding(0, Ui.dp(this, 6.0f), 0, 0);
        return textViewText;
    }

    private View buildQuickLaunchCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        TextView textViewText = Ui.text(this, "▶  启动红果短剧", 16.5f, -1);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText.setGravity(17);
        textViewText.setSingleLine(true);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-16745729);
        gradientDrawable.setCornerRadius(Ui.dp(this, 10.0f));
        textViewText.setBackground(gradientDrawable);
        textViewText.setLayoutParams(new LinearLayout.LayoutParams(-1, Ui.dp(this, 50.0f)));
        textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.launchHost();
            }
        });
        linearLayoutMacCard.addView(textViewText);
        TextView textViewText2 = Ui.text(this, "首次启动要在红果内同意协议并等适配完成。", 12.5f, -12829629);
        textViewText2.setPadding(0, Ui.dp(this, 9.0f), 0, 0);
        linearLayoutMacCard.addView(textViewText2);
        return linearLayoutMacCard;
    }

    
    public void launchHost() {
        try {
            Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage(Config.TARGET);
            if (launchIntentForPackage == null) {
                toast("未安装红果短剧");
            } else {
                launchIntentForPackage.addFlags(268435456);
                startActivity(launchIntentForPackage);
            }
        } catch (Throwable th) {
            toast("启动失败：" + th);
        }
    }

    private View buildAdapterCard() {
        long longVersionCode;
        String str;
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "适配详情"));
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(Config.TARGET, 0);
            str = packageInfo.versionName;
            longVersionCode = packageInfo.getLongVersionCode();
        } catch (Throwable th) {
            longVersionCode = 0;
            str = "读取失败";
        }
        linearLayoutMacCard.addView(darkLine("宿主：红果 " + str + "（" + longVersionCode + "）"));
        linearLayoutMacCard.addView(darkLine("模块：v4.9（409）"));
        TextView textViewText = Ui.text(this, ClassScanner.cacheSummaryShort(), 12.0f, -12829629);
        textViewText.setPadding(0, Ui.dp(this, 6.0f), 0, 0);
        linearLayoutMacCard.addView(textViewText);
        TextView textViewText2 = Ui.text(this, "详细清单：红果内「我的 → 设置 → 白果助手 → 适配详情」", 12.0f, -12829629);
        textViewText2.setPadding(0, Ui.dp(this, 6.0f), 0, 0);
        linearLayoutMacCard.addView(textViewText2);
        return linearLayoutMacCard;
    }

    private View buildSwitchesCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "功能开关"));
        LinearLayout linearLayout = new LinearLayout(this);
        this.switchBox = linearLayout;
        linearLayout.setOrientation(1);
        linearLayoutMacCard.addView(this.switchBox);
        refreshSwitches();
        return linearLayoutMacCard;
    }

    private void refreshSwitches() {
        LinearLayout linearLayout = this.switchBox;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        for (int i = 0; i < Config.ITEMS.length; i++) {
            Config.Item item = Config.ITEMS[i];
            if (Config.KEY_CLEAN.equals(item.key) || Config.KEY_PENDANT.equals(item.key) || Config.KEY_MAX_QUALITY.equals(item.key)) {
                if (this.switchBox.getChildCount() > 0) {
                    this.switchBox.addView(Ui.divider(this));
                }
                if (Config.KEY_CLEAN.equals(item.key)) {
                    this.switchBox.addView(entryRow("清屏功能设置", "双击清屏 / 清屏提示 / 清屏保留控件", new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            HideCustom.showKeepPicker(SettingsActivity.this, null, false);
                        }
                    }));
                } else if (Config.KEY_PENDANT.equals(item.key)) {
                    this.switchBox.addView(entryRow("控件隐藏设置", "总开关 + 逐项勾选（已隐藏 " + hideCount() + " 项）", new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.4
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            HideCustom.showPicker(SettingsActivity.this, null, false);
                        }
                    }));
                } else if (Config.KEY_MAX_QUALITY.equals(item.key)) {
                    this.switchBox.addView(entryRow("强制画质设置", "开关 + 档位一起设 · 当前 " + ForceMaxQuality.qualityLabel(), new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.5
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            ForceMaxQuality.showPicker(SettingsActivity.this, null, false);
                        }
                    }));
                }
            }
        }
    }

    private View buildRemainderSwitchesCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "其它开关"));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        for (int i = 0; i < Config.ITEMS.length; i++) {
            Config.Item item = Config.ITEMS[i];
            if (Config.KEY_STATUSBAR.equals(item.key) || Config.KEY_ADS.equals(item.key) || Config.KEY_VIP.equals(item.key) || Config.KEY_DL_LIMIT.equals(item.key)) {
                if (linearLayout.getChildCount() > 0) {
                    linearLayout.addView(Ui.divider(this));
                }
                linearLayout.addView(buildSwitchRow(item.title, item.desc, ConfigIO.getBoolean(this.conf, item.key, Config.def(item.key)), simplePutListener(item)));
                if (Config.KEY_VIP.equals(item.key)) {
                    linearLayout.addView(Ui.divider(this));
                    linearLayout.addView(buildSwitchRow("长按底栏「我的」打开设置", "主页长按底栏「我的」直接开这个窗；单击仍是正常切换。", ConfigIO.getBoolean(this.conf, Config.KEY_QUICK_ENTRY, Config.def(Config.KEY_QUICK_ENTRY)), new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.SettingsActivity.6
                        @Override // android.widget.CompoundButton.OnCheckedChangeListener
                        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                            if (ConfigIO.put(Config.KEY_QUICK_ENTRY, z)) {
                                SettingsActivity.this.conf = ConfigIO.readAll();
                                SettingsActivity.this.toast((z ? "已开启 " : "已关闭 ") + "长按底栏「我的」打开设置");
                            } else {
                                SettingsActivity.this.toast("写入失败：请先授予「所有文件访问权限」");
                                compoundButton.setChecked(!z);
                            }
                        }
                    }));
                }
            }
        }
        linearLayoutMacCard.addView(linearLayout);
        return linearLayoutMacCard;
    }

    private CompoundButton.OnCheckedChangeListener simplePutListener(final Config.Item item) {
        return new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.SettingsActivity.7
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (ConfigIO.put(item.key, z)) {
                    SettingsActivity.this.conf = ConfigIO.readAll();
                    SettingsActivity.this.toast((z ? "已开启 " : "已关闭 ") + item.title + "（重启红果生效）");
                } else {
                    SettingsActivity.this.toast("写入失败：请先授予「所有文件访问权限」");
                    compoundButton.setChecked(!z);
                }
            }
        };
    }

    private int hideCount() {
        int i = 0;
        try {
            Map<String, String> all = ConfigIO.readAll();
            i = ConfigIO.getBoolean(all, Config.KEY_HIDE_GIFT, Config.def(Config.KEY_HIDE_GIFT)) ? 1 : 0;
            if (ConfigIO.getBoolean(all, Config.KEY_HIDE_SHOP, Config.def(Config.KEY_HIDE_SHOP))) {
                i++;
            }
            return ConfigIO.getBoolean(all, Config.KEY_HIDE_GOLD, Config.def(Config.KEY_HIDE_GOLD)) ? i + 1 : i;
        } catch (Throwable th) {
            return i;
        }
    }

    private View entryRow(String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, Ui.dp(this, 8.0f), 0, Ui.dp(this, 8.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(Ui.text(this, str, 15.5f, -15658732), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = Ui.text(this, "›", 24.0f, -16745729);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText.setGravity(17);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        TextView textViewText2 = Ui.text(this, str2, 12.5f, -12829629);
        textViewText2.setPadding(0, Ui.dp(this, 3.0f), 0, 0);
        linearLayout.addView(textViewText2);
        Ui.clickDeep(linearLayout, onClickListener);
        return linearLayout;
    }

    private View buildSwitchRow(String str, String str2, boolean z, CompoundButton.OnCheckedChangeListener onCheckedChangeListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, Ui.dp(this, 8.0f), 0, Ui.dp(this, 8.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(this, str, 15.5f, -15658732));
        if (str2 != null && !str2.isEmpty()) {
            TextView textViewText = Ui.text(this, str2, 12.5f, -12829629);
            textViewText.setPadding(0, Ui.dp(this, 3.0f), 0, 0);
            linearLayout2.addView(textViewText);
        }
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(this);
        iosSwitch.setChecked(z);
        iosSwitch.setOnCheckedChangeListener(onCheckedChangeListener);
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    
    public void setLauncherVisible(boolean z) {
        int i;
        try {
            PackageManager packageManager = getPackageManager();
            try {
                packageManager.setComponentEnabledSetting(new ComponentName(this, (Class<?>) SettingsActivity.class), 1, 1);
            } catch (Throwable th) {
            }
            ComponentName componentName = new ComponentName(this, getPackageName() + ".LauncherAlias");
            if (z) {
                i = 1;
            } else {
                i = 2;
            }
            packageManager.setComponentEnabledSetting(componentName, i, 1);
        } catch (Throwable th2) {
            toast("设置桌面图标失败：" + th2);
        }
    }

    private View buildSpeedCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "播放倍速设置"));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, Ui.dp(this, 4.0f), 0, Ui.dp(this, 4.0f));
        linearLayout.addView(Ui.text(this, "1.75x 档位 / 锁定倍数 / 记忆倍数 / 操作提示", 12.5f, -12829629));
        TextView textViewText = Ui.text(this, "当前：" + PlaySpeed.fixLabel() + "\u3000点击修改", 12.5f, -16745729);
        textViewText.setPadding(0, Ui.dp(this, 4.0f), 0, 0);
        linearLayout.addView(textViewText);
        Ui.clickDeep(linearLayout, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                PlaySpeed.showFixPicker(SettingsActivity.this, null);
            }
        });
        linearLayoutMacCard.addView(linearLayout);
        return linearLayoutMacCard;
    }

    private View buildHotfixCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "热更新"));
        linearLayoutMacCard.addView(buildSwitchRow("禁用热更新", "挡住红果的热修补丁（会在运行时改宿主类）。重启红果生效。", HotUpdate.enabled(), new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.SettingsActivity.9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                HotUpdate.setEnabled(z);
                SettingsActivity.this.toast(z ? "已开启「禁用热更新」（重启红果生效）" : "已关闭「禁用热更新」（重启红果生效）");
            }
        }));
        return linearLayoutMacCard;
    }

    private View buildDebugCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "调试设置"));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, Ui.dp(this, 4.0f), 0, Ui.dp(this, 4.0f));
        linearLayout.addView(Ui.text(this, "日志开关，里面还有适配详情", 12.5f, -12829629));
        TextView textViewText = Ui.text(this, "当前：" + LogMode.label() + "\u3000点击修改", 12.5f, -16745729);
        textViewText.setPadding(0, Ui.dp(this, 4.0f), 0, 0);
        linearLayout.addView(textViewText);
        Ui.clickDeep(linearLayout, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LogMode.showPicker(SettingsActivity.this, null);
            }
        });
        linearLayoutMacCard.addView(linearLayout);
        linearLayoutMacCard.addView(Ui.divider(this));
        linearLayoutMacCard.addView(buildSwitchRow("隐藏桌面图标", "关掉=桌面出现图标；开着=只从 LSPosed 里进（重装 APK 可恢复）", ConfigIO.getBoolean(this.conf, Config.KEY_HIDE_LAUNCHER, Config.def(Config.KEY_HIDE_LAUNCHER)), new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.SettingsActivity.11
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (!ConfigIO.put(Config.KEY_HIDE_LAUNCHER, z)) {
                    SettingsActivity.this.toast("写入失败：请先授予「所有文件访问权限」");
                    compoundButton.setChecked(!z);
                    return;
                }
                SettingsActivity.this.setLauncherVisible(!z);
                if (z) {
                    SettingsActivity.this.toast("桌面图标已隐藏（重装 APK 可恢复）");
                } else {
                    SettingsActivity.this.toast("桌面图标已恢复");
                }
            }
        }));
        return linearLayoutMacCard;
    }

    private View buildDpiCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "显示缩放（DPI）设置"));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(0, Ui.dp(this, 4.0f), 0, Ui.dp(this, 4.0f));
        linearLayout.addView(Ui.text(this, "红果界面整体缩放（不动系统）", 12.5f, -12829629));
        TextView textViewText = Ui.text(this, "当前：" + dpiLabel() + "\u3000点击修改", 12.5f, -16745729);
        textViewText.setPadding(0, Ui.dp(this, 4.0f), 0, 0);
        linearLayout.addView(textViewText);
        Ui.clickDeep(linearLayout, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DensityScale.showPicker(SettingsActivity.this, null);
            }
        });
        linearLayoutMacCard.addView(linearLayout);
        return linearLayoutMacCard;
    }

    private int dpiPercent() {
        try {
            Map<String, String> all = ConfigIO.readAll();
            String str = all == null ? null : all.get(Config.KEY_DPI);
            if (str != null && str.trim().length() != 0) {
                return Integer.parseInt(str.trim());
            }
            return 100;
        } catch (Throwable th) {
            return 100;
        }
    }

    private String dpiLabel() {
        int iDpiPercent = dpiPercent();
        return iDpiPercent == 100 ? "默认（100%）" : iDpiPercent + "%";
    }

    private View buildActionsCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "操作"));
        TextView textViewMacBtn = Ui.macBtn(this, "清除适配缓存并重新适配", false);
        textViewMacBtn.setTextColor(-50384);
        textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.confirmClear();
            }
        });
        linearLayoutMacCard.addView(textViewMacBtn);
        return linearLayoutMacCard;
    }

    
    public void confirmClear() {
        try {
            final Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(1);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(-1);
            gradientDrawable.setCornerRadius(Ui.dp(this, 14.0f));
            gradientDrawable.setStroke(Math.max(1, Ui.dp(this, 0.5f)), -1710614);
            linearLayout.setBackground(gradientDrawable);
            TextView textViewText = Ui.text(this, "清除适配缓存", 16.5f, -15658732);
            textViewText.setTypeface(Typeface.DEFAULT_BOLD);
            textViewText.setGravity(17);
            textViewText.setPadding(Ui.dp(this, 20.0f), Ui.dp(this, 18.0f), Ui.dp(this, 20.0f), 0);
            linearLayout.addView(textViewText);
            TextView textViewText2 = Ui.text(this, "会删除适配结果、协议记录和功能配置，下次打开红果重新适配。", 12.5f, -12829629);
            textViewText2.setGravity(17);
            textViewText2.setLineSpacing(Ui.dp(this, 3.0f), 1.0f);
            textViewText2.setPadding(Ui.dp(this, 20.0f), Ui.dp(this, 8.0f), Ui.dp(this, 20.0f), Ui.dp(this, 18.0f));
            linearLayout.addView(textViewText2);
            linearLayout.addView(confirmHair());
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            TextView textViewConfirmBtn = confirmBtn("取消", -16745729, false, new Runnable() { // from class: com.hgdj.mod.SettingsActivity.14
                @Override // java.lang.Runnable
                public void run() {
                    dialog.dismiss();
                }
            });
            TextView textViewConfirmBtn2 = confirmBtn("确定清除", -50384, true, new Runnable() { // from class: com.hgdj.mod.SettingsActivity.15
                @Override // java.lang.Runnable
                public void run() {
                    dialog.dismiss();
                    SettingsActivity.this.doClearCache();
                }
            });
            linearLayout2.addView(textViewConfirmBtn, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.addView(confirmHair(), new LinearLayout.LayoutParams(Math.max(1, Ui.dp(this, 0.5f)), Ui.dp(this, 47.0f)));
            linearLayout2.addView(textViewConfirmBtn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.addView(linearLayout2);
            dialog.setContentView(linearLayout);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0));
                window.setLayout(Math.min(Ui.dp(this, 300.0f), getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 56.0f)), -2);
                window.setGravity(17);
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.dimAmount = 0.28f;
                window.addFlags(2);
                window.setAttributes(attributes);
            }
        } catch (Throwable th) {
            new AlertDialog.Builder(this).setTitle("清除适配缓存").setMessage("将删除适配结果、免责声明记录与功能配置。\n下次打开红果需要重新适配并重启生效。\n\n确定要清除吗？").setPositiveButton("确定清除", new DialogInterface.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.16
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    SettingsActivity.this.doClearCache();
                }
            }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
        }
    }

    private View confirmHair() {
        View view = new View(this);
        view.setBackgroundColor(-1710614);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(1, Ui.dp(this, 0.5f))));
        return view;
    }

    private TextView confirmBtn(String str, int i, boolean z, final Runnable runnable) {
        TextView textViewText = Ui.text(this, str, 15.5f, i);
        textViewText.setGravity(17);
        textViewText.setPadding(0, Ui.dp(this, 14.0f), 0, Ui.dp(this, 14.0f));
        if (z) {
            textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        }
        textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        return textViewText;
    }

    
    public void doClearCache() {
        String str;
        StringBuilder sb = new StringBuilder();
        String[] strArr = {ClassScanner.cachePaths()[0], ClassScanner.cachePaths()[1], ConfigIO.SHARED_PATH, ConfigIO.PRIVATE_PATH};
        int i = 0;
        boolean z = false;
        while (true) {
            String str2 = "已删除";
            if (i >= 4) {
                break;
            }
            String str3 = strArr[i];
            File file = new File(str3);
            if (!file.exists()) {
                str2 = "不存在（跳过）";
            } else {
                try {
                    if (file.delete()) {
                        z = true;
                    } else {
                        str2 = "删除失败（权限不足）";
                    }
                } catch (Throwable th) {
                    str2 = "删除异常: " + th.getClass().getSimpleName();
                }
            }
            sb.append(str3).append('\n').append("  → ").append(str2).append('\n');
            i++;
        }
        int i2 = 0;
        for (String str4 : sb.toString().split("\n")) {
            if (str4.contains("已删除")) {
                i2++;
            }
        }
        if (z) {
            str = "已清除 " + i2 + " 个文件，下次打开红果将重新适配";
        } else {
            str = "清除失败：没有可删除的文件（或权限不足）";
        }
        toast(str);
        reload();
    }

    private boolean hasAllFilesAccess() {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                return Environment.isExternalStorageManager();
            }
            return checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
        } catch (Throwable th) {
            return false;
        }
    }

    
    public void openAllFilesSettings() {
        try {
            Intent intent = new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION");
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        } catch (Throwable th) {
            try {
                startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
            } catch (Throwable th2) {
                toast("请到系统设置 → 应用 → 权限授予「所有文件访问」");
            }
        }
    }

    private View buildSponsorCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textViewText = Ui.text(this, "❤ 赞助支持", 15.5f, -50384);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout2.addView(textViewText);
        TextView textViewText2 = Ui.text(this, Config.SPONSOR_DESC, 12.5f, -12829629);
        textViewText2.setPadding(0, Ui.dp(this, 3.0f), 0, 0);
        linearLayout2.addView(textViewText2);
        linearLayout.addView(linearLayout2);
        linearLayout.addView(Ui.text(this, "›", 19.0f, -12829629));
        linearLayoutMacCard.addView(linearLayout);
        Ui.clickDeep(linearLayoutMacCard, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SettingsActivity.this.showSponsorDialog();
            }
        });
        linearLayoutMacCard.addView(Ui.divider(this));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout4.addView(Ui.text(this, "作者主页", 15.5f, -15658732));
        TextView textViewText3 = Ui.text(this, "点击访问作者酷安主页", 12.5f, -12829629);
        textViewText3.setPadding(0, Ui.dp(this, 3.0f), 0, 0);
        linearLayout4.addView(textViewText3);
        linearLayout3.addView(linearLayout4);
        linearLayout3.addView(Ui.text(this, "›", 19.0f, -12829629));
        linearLayoutMacCard.addView(linearLayout3);
        Ui.clickDeep(linearLayout3, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Ui.openAuthorHome(SettingsActivity.this);
            }
        });
        linearLayoutMacCard.addView(Ui.divider(this));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout6.addView(Ui.text(this, "项目主页（GitHub）", 15.5f, -15658732));
        TextView textViewText4 = Ui.text(this, "点击跳转系统浏览器打开 https://github.com/sufa3317/HG_Mod", 12.5f, -12829629);
        textViewText4.setPadding(0, Ui.dp(this, 3.0f), 0, 0);
        linearLayout6.addView(textViewText4);
        linearLayout5.addView(linearLayout6);
        linearLayout5.addView(Ui.text(this, "›", 19.0f, -12829629));
        linearLayoutMacCard.addView(linearLayout5);
        Ui.clickDeep(linearLayout5, new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Ui.submit(SettingsActivity.this, Config.GITHUB_URL);
            }
        });
        return linearLayoutMacCard;
    }

    
    public void showSponsorDialog() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Ui.dp(this, 20.0f), Ui.dp(this, 18.0f), Ui.dp(this, 20.0f), Ui.dp(this, 8.0f));
        TextView textViewText = Ui.text(this, "❤ 赞助支持", 16.5f, -50384);
        textViewText.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView(textViewText);
        linearLayout.addView(Ui.divider(this));
        TextView textViewText2 = Ui.text(this, Config.SPONSOR_DESC, 12.5f, -12829629);
        textViewText2.setPadding(0, Ui.dp(this, 6.0f), 0, 0);
        linearLayout.addView(textViewText2);
        ImageView imageView = new ImageView(this);
        try {
            InputStream inputStreamOpen = getAssets().open("sponsor.png");
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
            inputStreamOpen.close();
            if (bitmapDecodeStream != null) {
                imageView.setImageBitmap(bitmapDecodeStream);
                imageView.setAdjustViewBounds(true);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(this, 220.0f), Ui.dp(this, 220.0f));
                layoutParams.topMargin = Ui.dp(this, 14.0f);
                layoutParams.gravity = 1;
                imageView.setLayoutParams(layoutParams);
                imageView.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.SettingsActivity.21
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        SettingsActivity.this.showQrFull();
                    }
                });
                linearLayout.addView(imageView);
            }
        } catch (Throwable th) {
            TextView textViewMono = Ui.mono(this, "（赞赏码资源缺失：assets/sponsor.png）");
            textViewMono.setPadding(0, Ui.dp(this, 14.0f), 0, 0);
            linearLayout.addView(textViewMono);
        }
        TextView textViewText3 = Ui.text(this, "点击二维码可放大查看", 12.0f, -12829629);
        textViewText3.setPadding(0, Ui.dp(this, 8.0f), 0, 0);
        linearLayout.addView(textViewText3);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setView(linearLayout).setPositiveButton("关闭", (DialogInterface.OnClickListener) null).create();
        roundDark(alertDialogCreate);
        alertDialogCreate.show();
    }

    
    public void showQrFull() {
        try {
            InputStream inputStreamOpen = getAssets().open("sponsor.png");
            Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
            inputStreamOpen.close();
            if (bitmapDecodeStream == null) {
                return;
            }
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(bitmapDecodeStream);
            imageView.setAdjustViewBounds(true);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setView(imageView).setPositiveButton("关闭", (DialogInterface.OnClickListener) null).create();
            roundDark(alertDialogCreate);
            alertDialogCreate.show();
        } catch (Throwable th) {
        }
    }

    private void roundDark(AlertDialog alertDialog) {
        Ui.darkDialog(alertDialog, this);
    }

    private View buildHelpCard() {
        LinearLayout linearLayoutMacCard = Ui.macCard(this);
        linearLayoutMacCard.addView(Ui.section(this, "注意事项"));
        linearLayoutMacCard.addView(darkLine("· 首次使用需授予「所有文件访问权限」（本页会自动跳系统设置页）"));
        linearLayoutMacCard.addView(darkLine("· 红果升级/降级后会自动重新适配，之后重启红果生效"));
        TextView textViewText = Ui.text(this, "⚠️ 注意与声明\n本项目仅供学习以及技术交流，开发者不对此模块造成的任何后果承担责任。", 12.5f, -50384);
        textViewText.setLineSpacing(Ui.dp(this, 3.0f), 1.0f);
        textViewText.setPadding(0, Ui.dp(this, 7.0f), 0, 0);
        linearLayoutMacCard.addView(textViewText);
        return linearLayoutMacCard;
    }

    
    public void toast(String str) {
        try {
            Toast.makeText(this, str, 0).show();
        } catch (Throwable th) {
        }
    }
}
