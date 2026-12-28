package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;


public final class InjectSettings {
    public static final String NAME = "InjectSettings";
    private static volatile ClassLoader sCl;

    private InjectSettings() {
    }

    public static void install(ClassLoader classLoader) {
        sCl = classLoader;
        try {
            String str = ClassScanner.get("set.activity");
            if (str == null) {
                HookKit.log("InjectSettings: 未定位设置页类，跳过注入");
                return;
            }
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
            if (clsLoadClass == null) {
                HookKit.log("InjectSettings: 加载设置页类失败，跳过注入");
                return;
            }
            String strEntryMethod = ClassScanner.entryMethod();
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet();
            linkedHashSet.add(strEntryMethod);
            linkedHashSet.add("s1");
            linkedHashSet.add("t1");
            linkedHashSet.add("m1");
            linkedHashSet.add("n1");
            int i = 0;
            for (String str2 : linkedHashSet) {
                if (str2 != null && !str2.isEmpty()) {
                    HookKit.hookAfter(clsLoadClass, str2, new HookKit.After() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda15
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            InjectSettings.insertItem(obj, obj2);
                        }
                    });
                    i++;
                }
            }
            HookKit.log("InjectSettings: 已挂载 " + str + " 入口方法=" + strEntryMethod + "，兜底尝试 " + i + " 个方法名");
        } catch (Throwable th) {
            HookKit.log("InjectSettings: 安装失败 " + th);
        }
    }

    
    public static void insertItem(Object obj, Object obj2) {
        Object objBuildItem;
        try {
            if (obj2 instanceof List) {
                List list = (List) obj2;
                if ((obj instanceof Activity) && (objBuildItem = buildItem((Activity) obj)) != null) {
                    list.add(0, objBuildItem);
                    HookKit.log("InjectSettings: 已插入白果助手入口(顶部)，当前列表项数=" + list.size());
                }
            }
        } catch (Throwable th) {
            HookKit.log("InjectSettings: insertItem 失败 " + th);
        }
    }

    private static Object buildItem(final Activity activity) {
        ClassLoader classLoader = activity.getClass().getClassLoader();
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, ClassScanner.get("set.itembase"));
            if (clsLoadClass == null) {
                HookKit.log("InjectSettings: 未找到设置项基类 " + ClassScanner.get("set.itembase"));
                return null;
            }
            Object objNewInstance = clsLoadClass.newInstance();
            setField(objNewInstance, "e", Config.TAG);
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, ClassScanner.get("set.callback"));
            if (clsLoadClass2 == null) {
                HookKit.log("InjectSettings: 未找到点击回调接口 " + ClassScanner.get("set.callback"));
                return null;
            }
            setField(objNewInstance, "n", Proxy.newProxyInstance(classLoader, new Class[]{clsLoadClass2}, new InvocationHandler() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda1
                @Override // java.lang.reflect.InvocationHandler
                public final Object invoke(Object obj, Method method, Object[] objArr) {
                    return InjectSettings.lambda$buildItem$1(activity, obj, method, objArr);
                }
            }));
            setField(objNewInstance, "o", null);
            setField(objNewInstance, "p", null);
            return objNewInstance;
        } catch (Throwable th) {
            HookKit.log("InjectSettings: buildItem 失败 " + th);
            return null;
        }
    }

    static /* synthetic */ Object lambda$buildItem$1(Activity activity, Object obj, Method method, Object[] objArr) throws Throwable {
        if ("b".equals(method.getName())) {
            showDialog(activity);
            return null;
        }
        return null;
    }

    private static void setField(Object obj, String str, Object obj2) {
        try {
            Field field = obj.getClass().getField(str);
            field.setAccessible(true);
            field.set(obj, obj2);
        } catch (Throwable th) {
            try {
                Field declaredField = obj.getClass().getDeclaredField(str);
                declaredField.setAccessible(true);
                declaredField.set(obj, obj2);
            } catch (Throwable th2) {
                HookKit.log("InjectSettings: setField(" + str + ") 失败 " + th2);
            }
        }
    }

    private static View buildModuleIcon(Activity activity) {
        ApplicationInfo applicationInfoModuleAppInfo;
        int iDp = Ui.dp(activity, 36.0f);
        ImageView imageView = new ImageView(activity);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try {
            PackageManager packageManager = activity.getPackageManager();
            String packageName = activity.getPackageName();
            Drawable applicationIcon = null;
            try {
                applicationInfoModuleAppInfo = HookKit.moduleAppInfo();
            } catch (Throwable th) {
                applicationInfoModuleAppInfo = null;
            }
            if (applicationInfoModuleAppInfo != null && applicationInfoModuleAppInfo.packageName != null) {
                packageName = applicationInfoModuleAppInfo.packageName;
            }
            if (applicationInfoModuleAppInfo != null) {
                try {
                    applicationIcon = packageManager.getApplicationIcon(applicationInfoModuleAppInfo);
                } catch (Throwable th2) {
                }
                if (applicationIcon == null && applicationInfoModuleAppInfo.sourceDir != null) {
                    try {
                        PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(applicationInfoModuleAppInfo.sourceDir, 0);
                        if (packageArchiveInfo != null) {
                            packageArchiveInfo.applicationInfo.sourceDir = applicationInfoModuleAppInfo.sourceDir;
                            packageArchiveInfo.applicationInfo.publicSourceDir = applicationInfoModuleAppInfo.sourceDir;
                            applicationIcon = packageManager.getApplicationIcon(packageArchiveInfo.applicationInfo);
                        }
                    } catch (Throwable th3) {
                    }
                }
            }
            if (applicationIcon == null) {
                try {
                    applicationIcon = packageManager.getApplicationIcon(packageName);
                } catch (Throwable th4) {
                }
            }
            if (applicationIcon != null) {
                imageView.setImageDrawable(applicationIcon);
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setCornerRadius(Ui.dp(activity, 9.0f));
                imageView.setBackground(gradientDrawable);
                imageView.setClipToOutline(true);
                return imageView;
            }
        } catch (Throwable th5) {
            HookKit.log("InjectSettings: 读模块图标失败 " + th5);
        }
        TextView textView = new TextView(activity);
        textView.setText("✦");
        textView.setTextSize(20.0f);
        textView.setGravity(17);
        textView.setTextColor(-1);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(-16745729);
        gradientDrawable2.setCornerRadius(Ui.dp(activity, 9.0f));
        textView.setBackground(gradientDrawable2);
        textView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
        return textView;
    }

    static void showDialog(final Activity activity) {
        final boolean zRestoreOriginal = DensityScale.restoreOriginal(activity);
        if (activity == null) {
            return;
        }
        try {
            if (activity.isFinishing()) {
                return;
            }
            ConfigIO.init(activity);
            Map<String, String> all = ConfigIO.readAll();
            ScrollView scrollView = new ScrollView(activity);
            scrollView.setBackgroundColor(-855305);
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 14.0f), Ui.dp(activity, 8.0f));
            scrollView.addView(linearLayout);
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.addView(buildModuleIcon(activity));
            LinearLayout linearLayout3 = new LinearLayout(activity);
            linearLayout3.setOrientation(1);
            linearLayout3.setPadding(Ui.dp(activity, 12.0f), 0, 0, 0);
            TextView textView = new TextView(activity);
            textView.setText("v4.9 · 适配 红果 " + hostVersion(activity));
            textView.setTextSize(11.5f);
            textView.setTextColor(-1);
            textView.setGravity(17);
            textView.setPadding(Ui.dp(activity, 7.0f), Ui.dp(activity, 3.0f), Ui.dp(activity, 7.0f), Ui.dp(activity, 3.0f));
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadius(Ui.dp(activity, 6.0f));
            gradientDrawable.setColor(-33098);
            textView.setBackground(gradientDrawable);
            linearLayout3.addView(textView);
            linearLayout2.addView(linearLayout3);
            linearLayout.addView(Ui.macHeaderMac(activity, Config.TAG));
            linearLayout.addView(linearLayout2);
            linearLayout.addView(Ui.macHair(activity));
            TextView textViewText = Ui.text(activity, "改完要【强行停止红果】再打开才生效。", 12.5f, -7434605);
            textViewText.setPadding(0, Ui.dp(activity, 3.0f), 0, Ui.dp(activity, 6.0f));
            linearLayout.addView(textViewText);
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            linearLayout.addView(buildEntryCard(activity, "清屏功能设置", "双击清屏 / 清屏提示 / 清屏保留控件", new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.showKeepPicker(activity, new Runnable() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            InjectSettings.dismissQuietly(alertDialogArr[0]);
                        }
                    });
                }
            }));
            linearLayout.addView(buildHideEntryCard(activity, alertDialogArr));
            linearLayout.addView(buildEntryCard(activity, "强制画质设置", "开关 + 档位一起设 · 当前 " + ForceMaxQuality.qualityLabel(), new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ForceMaxQuality.showPicker(activity, new Runnable() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda14
                        @Override // java.lang.Runnable
                        public final void run() {
                            InjectSettings.dismissQuietly(alertDialogArr[0]);
                        }
                    }, true);
                }
            }));
            linearLayout.addView(buildEntryCard(activity, "播放倍速设置", "补 1.75x 档位 / 记忆/锁定倍数 · 当前 " + PlaySpeed.fixLabel(), new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    PlaySpeed.showFixPicker(activity, null, true);
                }
            }));
            linearLayout.addView(buildEntryCard(activity, "显示缩放（DPI）设置", "红果界面整体缩放（不动系统）· 当前 " + DensityScale.label(), new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    DensityScale.showPicker(activity, null, true);
                }
            }));
            linearLayout.addView(buildHotfixCard(activity));
            for (Config.Item item : Config.ITEMS) {
                if (Config.KEY_STATUSBAR.equals(item.key) || Config.KEY_ADS.equals(item.key) || Config.KEY_VIP.equals(item.key) || Config.KEY_DL_LIMIT.equals(item.key)) {
                    linearLayout.addView(buildSwitchCard(activity, all, item));
                }
            }
            linearLayout.addView(buildPlainSwitchCard(activity, all, "长按底栏「我的」打开设置", "主页长按底栏「我的」直接开这个窗；单击仍是正常切换。", Config.KEY_QUICK_ENTRY, Config.def(Config.KEY_QUICK_ENTRY)));
            linearLayout.addView(buildEntryCard(activity, "调试设置…", "日志开关 / 适配详情 · 当前「" + LogMode.label() + "」", new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    LogMode.showPicker(activity, null, true);
                }
            }));
            TextView textViewText2 = Ui.text(activity, "推荐适配版本：红果 7.3.9.32（当前 " + hostVersion(activity) + "）", 12.5f, -13318311);
            textViewText2.setPadding(0, Ui.dp(activity, 3.0f), 0, Ui.dp(activity, 2.0f));
            linearLayout.addView(textViewText2);
            LinearLayout linearLayout4 = new LinearLayout(activity);
            linearLayout4.setOrientation(0);
            linearLayout4.setPadding(0, Ui.dp(activity, 10.0f), 0, Ui.dp(activity, 14.0f));
            TextView textViewMacBtn = Ui.macBtn(activity, "清除缓存并重新适配", false);
            textViewMacBtn.setTextColor(-50384);
            textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    InjectSettings.confirmClearCache(activity);
                }
            });
            linearLayout4.addView(textViewMacBtn);
            linearLayout.addView(linearLayout4);
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            LinearLayout linearLayout5 = new LinearLayout(activity);
            linearLayout5.setOrientation(0);
            linearLayout5.setGravity(16);
            linearLayout5.setPadding(0, Ui.dp(activity, 2.0f), 0, Ui.dp(activity, 2.0f));
            LinearLayout linearLayout6 = new LinearLayout(activity);
            linearLayout6.setOrientation(1);
            linearLayout6.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewText3 = Ui.text(activity, "❤ 赞助支持", 15.5f, -50384);
            textViewText3.setTypeface(Typeface.DEFAULT_BOLD);
            linearLayout6.addView(textViewText3);
            TextView textViewText4 = Ui.text(activity, Config.SPONSOR_DESC, 12.5f, -7434605);
            textViewText4.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout6.addView(textViewText4);
            linearLayout5.addView(linearLayout6);
            linearLayout5.addView(Ui.text(activity, "›", 19.0f, -7434605));
            linearLayoutMacCard.addView(linearLayout5);
            Ui.clickDeep(linearLayoutMacCard, new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda8
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    InjectSettings.showSponsor(activity);
                }
            });
            linearLayout.addView(linearLayoutMacCard);
            LinearLayout linearLayoutMacCard2 = Ui.macCard(activity);
            LinearLayout linearLayout7 = new LinearLayout(activity);
            linearLayout7.setOrientation(0);
            linearLayout7.setGravity(16);
            LinearLayout linearLayout8 = new LinearLayout(activity);
            linearLayout8.setOrientation(1);
            linearLayout8.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout8.addView(Ui.text(activity, "作者酷安：@Yang_Ning", 15.5f, -15658732));
            TextView textViewText5 = Ui.text(activity, "点击复制酷安 ID", 12.5f, -7434605);
            textViewText5.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout8.addView(textViewText5);
            linearLayout7.addView(linearLayout8);
            linearLayout7.addView(Ui.text(activity, "›", 19.0f, -7434605));
            linearLayoutMacCard2.addView(linearLayout7);
            Ui.clickDeep(linearLayoutMacCard2, new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda9
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    Ui.copyText(activity, Config.AUTHOR_COOLAPK_ID, "酷安 ID 已复制");
                }
            });
            linearLayout.addView(linearLayoutMacCard2);
            LinearLayout linearLayoutMacCard3 = Ui.macCard(activity);
            LinearLayout linearLayout9 = new LinearLayout(activity);
            linearLayout9.setOrientation(0);
            linearLayout9.setGravity(16);
            LinearLayout linearLayout10 = new LinearLayout(activity);
            linearLayout10.setOrientation(1);
            linearLayout10.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout10.addView(Ui.text(activity, "项目主页：GitHub", 15.5f, -15658732));
            TextView textViewText6 = Ui.text(activity, "点击复制链接\nhttps://github.com/sufa3317/HG_Mod", 12.5f, -7434605);
            textViewText6.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout10.addView(textViewText6);
            linearLayout9.addView(linearLayout10);
            linearLayout9.addView(Ui.text(activity, "›", 19.0f, -7434605));
            linearLayoutMacCard3.addView(linearLayout9);
            Ui.clickDeep(linearLayoutMacCard3, new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    Ui.copyText(activity, Config.GITHUB_URL, "项目链接已复制");
                }
            });
            linearLayout.addView(linearLayoutMacCard3);
            TextView textViewMono = Ui.mono(activity, "配置: " + ConfigIO.path());
            textViewMono.setTextSize(9.0f);
            textViewMono.setTextColor(-7434605);
            textViewMono.setPadding(0, Ui.dp(activity, 4.0f), 0, 0);
            linearLayout.addView(textViewMono);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(scrollView).setPositiveButton("完成", (DialogInterface.OnClickListener) null).create();
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
            alertDialogArr[0] = alertDialogCreate;
            alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda11
                @Override // android.content.DialogInterface.OnDismissListener
                public final void onDismiss(DialogInterface dialogInterface) {
                    InjectSettings.lambda$showDialog$13(zRestoreOriginal, activity, dialogInterface);
                }
            });
        } catch (Throwable th) {
            if (zRestoreOriginal) {
                DensityScale.reapply(activity);
            }
            HookKit.log("InjectSettings: showDialog 失败 " + th);
            try {
                Toast.makeText(activity, "白果助手窗口打开失败", 0).show();
            } catch (Throwable th2) {
            }
        }
    }

    static /* synthetic */ void lambda$showDialog$13(boolean z, Activity activity, DialogInterface dialogInterface) {
        if (z) {
            DensityScale.reapply(activity);
        }
    }

    static int hideCount(Activity activity) {
        int iCount = HideCustom.count();
        try {
            Map<String, String> all = ConfigIO.readAll();
            if (ConfigIO.getBoolean(all, Config.KEY_HIDE_GIFT, Config.def(Config.KEY_HIDE_GIFT))) {
                iCount++;
            }
            if (ConfigIO.getBoolean(all, Config.KEY_HIDE_SHOP, Config.def(Config.KEY_HIDE_SHOP))) {
                iCount++;
            }
            return ConfigIO.getBoolean(all, Config.KEY_HIDE_GOLD, Config.def(Config.KEY_HIDE_GOLD)) ? iCount + 1 : iCount;
        } catch (Throwable th) {
            return iCount;
        }
    }

    private static View buildHotfixCard(final Activity activity) {
        LinearLayout linearLayoutMacCard = Ui.macCard(activity);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, "禁用热更新", 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, "挡住红果的热修补丁（会在运行时改宿主类）。重启红果生效。", 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(HotUpdate.enabled());
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.InjectSettings.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                HotUpdate.setEnabled(z);
                Toast.makeText(activity, (z ? "已开启「禁用热更新」" : "已关闭「禁用热更新」") + "（重启红果生效）", 0).show();
            }
        });
        linearLayout.addView(iosSwitch);
        linearLayoutMacCard.addView(linearLayout);
        return linearLayoutMacCard;
    }

    private static View buildPlainSwitchCard(final Activity activity, Map<String, String> map, final String str, String str2, final String str3, boolean z) {
        LinearLayout linearLayoutMacCard = Ui.macCard(activity);
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, str, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str2, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(ConfigIO.getBoolean(map, str3, z));
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.InjectSettings.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                try {
                    ConfigIO.put(str3, z2);
                    Toast.makeText(activity, (z2 ? "已开启 " : "已关闭 ") + str + "（重启红果生效）", 0).show();
                } catch (Throwable th) {
                }
            }
        });
        linearLayout.addView(iosSwitch);
        linearLayoutMacCard.addView(linearLayout);
        return linearLayoutMacCard;
    }

    private static View buildEntryCard(Activity activity, String str, String str2, View.OnClickListener onClickListener) {
        LinearLayout linearLayoutMacCard = Ui.macCard(activity);
        linearLayoutMacCard.addView(entryRow(activity, str, str2));
        if (onClickListener != null) {
            Ui.clickDeep(linearLayoutMacCard, onClickListener);
        }
        return linearLayoutMacCard;
    }

    
    public static void dismissQuietly(AlertDialog alertDialog) {
        if (alertDialog != null) {
            try {
                if (alertDialog.isShowing()) {
                    alertDialog.dismiss();
                }
            } catch (Throwable th) {
            }
        }
    }

    private static LinearLayout entryRow(Activity activity, String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, str, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str2, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        TextView textViewText2 = Ui.text(activity, "›", 24.0f, -16745729);
        textViewText2.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText2.setGravity(17);
        linearLayout.addView(textViewText2);
        return linearLayout;
    }

    
    public static void confirmClearCache(final Activity activity) {
        try {
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 16.0f), Ui.dp(activity, 14.0f), Ui.dp(activity, 16.0f), Ui.dp(activity, 10.0f));
            linearLayout.addView(Ui.macHeaderMac(activity, "清除适配缓存"));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            TextView textViewText = Ui.text(activity, "清除后会重新扫描红果的类名（下次启动自动完成），扫描完成前部分功能可能不生效。", 15.5f, -15658732);
            textViewText.setLineSpacing(Ui.dp(activity, 4.0f), 1.0f);
            linearLayoutMacCard.addView(textViewText);
            linearLayout.addView(linearLayoutMacCard);
            final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            TextView textViewMacBtn = Ui.macBtn(activity, "取消", false);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, Ui.dp(activity, 40.0f), 1.0f);
            layoutParams.rightMargin = Ui.dp(activity, 8.0f);
            textViewMacBtn.setLayoutParams(layoutParams);
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    alertDialogCreate.dismiss();
                }
            });
            TextView textViewMacBtn2 = Ui.macBtn(activity, "确定清除", true);
            textViewMacBtn2.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(activity, 40.0f), 1.0f));
            textViewMacBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda13
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    InjectSettings.lambda$confirmClearCache$15(alertDialogCreate, activity, view);
                }
            });
            linearLayout2.addView(textViewMacBtn);
            linearLayout2.addView(textViewMacBtn2);
            linearLayout.addView(linearLayout2);
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$confirmClearCache$15(AlertDialog alertDialog, Activity activity, View view) {
        try {
            alertDialog.dismiss();
        } catch (Throwable th) {
        }
        try {
            ClassScanner.clearCacheOnly();
            Toast.makeText(activity, "适配缓存已清除，重启红果后自动重新扫描并提示结果", 1).show();
        } catch (Throwable th2) {
            Toast.makeText(activity, "清除失败：" + th2, 0).show();
        }
    }

    private static View buildSwitchCard(Activity activity, Map<String, String> map, Config.Item item) {
        LinearLayout linearLayoutMacCard = Ui.macCard(activity);
        linearLayoutMacCard.addView(switchRow(activity, map, item));
        return linearLayoutMacCard;
    }

    private static LinearLayout switchRow(final Activity activity, Map<String, String> map, final Config.Item item) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, item.title, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, item.desc, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(ConfigIO.getBoolean(map, item.key, Config.def(item.key)));
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.InjectSettings.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                try {
                    ConfigIO.put(item.key, z);
                    Toast.makeText(activity, (z ? "已开启 " : "已关闭 ") + item.title + "（重启红果生效）", 0).show();
                } catch (Throwable th) {
                    HookKit.log("InjectSettings: 写配置失败 " + th);
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    private static View buildHideEntryCard(final Activity activity, final AlertDialog[] alertDialogArr) {
        boolean z;
        try {
            z = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_PENDANT, Config.def(Config.KEY_PENDANT));
        } catch (Throwable th) {
            z = true;
        }
        LinearLayout linearLayoutMacCard = Ui.macCard(activity);
        linearLayoutMacCard.addView(entryRow(activity, "控件隐藏设置", (z ? Config.SPONSOR_CODE : "【已关闭】") + "总开关 + 逐项勾选 · 已隐藏 " + hideCount(activity) + " 项"));
        Ui.clickDeep(linearLayoutMacCard, new View.OnClickListener() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.showPicker(activity, new Runnable() { // from class: com.hgdj.mod.InjectSettings$$ExternalSyntheticLambda16
                    @Override // java.lang.Runnable
                    public final void run() {
                        InjectSettings.dismissQuietly(alertDialogArr[0]);
                    }
                });
            }
        });
        return linearLayoutMacCard;
    }

    
    public static void showSponsor(Activity activity) {
        try {
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 24.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 24.0f), Ui.dp(activity, 8.0f));
            TextView textViewText = Ui.text(activity, "❤ 赞助支持", 16.5f, -50384);
            textViewText.setTypeface(Typeface.DEFAULT_BOLD);
            linearLayout.addView(textViewText);
            linearLayout.addView(Ui.divider(activity));
            TextView textViewText2 = Ui.text(activity, Config.SPONSOR_DESC, 12.5f, -15658732);
            textViewText2.setPadding(0, Ui.dp(activity, 6.0f), 0, 0);
            linearLayout.addView(textViewText2);
            Bitmap bitmapLoadModuleAssetBitmap = loadModuleAssetBitmap("sponsor.png");
            if (bitmapLoadModuleAssetBitmap != null) {
                ImageView imageView = new ImageView(activity);
                imageView.setImageBitmap(bitmapLoadModuleAssetBitmap);
                imageView.setAdjustViewBounds(true);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(activity, 220.0f), -2);
                layoutParams.topMargin = Ui.dp(activity, 12.0f);
                layoutParams.gravity = 1;
                imageView.setLayoutParams(layoutParams);
                linearLayout.addView(imageView);
            } else {
                TextView textViewMono = Ui.mono(activity, "（赞赏码读取失败：模块 assets/sponsor.png）");
                textViewMono.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
                linearLayout.addView(textViewMono);
            }
            if (!Config.SPONSOR_CODE.trim().isEmpty()) {
                TextView textViewMono2 = Ui.mono(activity, Config.SPONSOR_CODE);
                textViewMono2.setTextIsSelectable(true);
                textViewMono2.setPadding(0, Ui.dp(activity, 10.0f), 0, 0);
                linearLayout.addView(textViewMono2);
            }
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setPositiveButton("关闭", (DialogInterface.OnClickListener) null).create();
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th) {
            HookKit.log("InjectSettings: 赞助弹窗失败 " + th);
        }
    }

    private static Bitmap loadModuleAssetBitmap(String str) {
        InputStream inputStream;
        ZipFile zipFile;
        try {
            ApplicationInfo applicationInfoModuleAppInfo = HookKit.moduleAppInfo();
            if (applicationInfoModuleAppInfo != null && applicationInfoModuleAppInfo.sourceDir != null) {
                ZipFile zipFile2 = new ZipFile(applicationInfoModuleAppInfo.sourceDir);
                try {
                    ZipEntry entry = zipFile2.getEntry("assets/" + str);
                    if (entry == null) {
                        HookKit.log("InjectSettings: 模块 APK 里没有 assets/" + str);
                        try {
                            zipFile2.close();
                        } catch (Throwable th) {
                        }
                        return null;
                    }
                    InputStream inputStream2 = zipFile2.getInputStream(entry);
                    try {
                        Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStream2);
                        HookKit.log("InjectSettings: 读 assets/" + str + " -> " + (bitmapDecodeStream == null ? "解码失败" : bitmapDecodeStream.getWidth() + "x" + bitmapDecodeStream.getHeight()));
                        if (inputStream2 != null) {
                            try {
                                inputStream2.close();
                            } catch (Throwable th2) {
                            }
                        }
                        try {
                            zipFile2.close();
                        } catch (Throwable th3) {
                        }
                        return bitmapDecodeStream;
                    } catch (Throwable th4) {
                        inputStream = inputStream2;
                        th = th4;
                        zipFile = zipFile2;
                        try {
                            HookKit.log("InjectSettings: 读 assets/" + str + " 失败 " + th);
                            return null;
                        } finally {
                            if (inputStream != null) {
                                try {
                                    inputStream.close();
                                } catch (Throwable th5) {
                                }
                            }
                            if (zipFile != null) {
                                try {
                                    zipFile.close();
                                } catch (Throwable th6) {
                                }
                            }
                        }
                    }
                } catch (Throwable th7) {
                    th = th7;
                    zipFile = zipFile2;
                    inputStream = null;
                }
            }
            HookKit.log("InjectSettings: 拿不到模块 APK 路径，无法读 assets/" + str);
            return null;
        } catch (Throwable th8) {
            th = th8;
            inputStream = null;
            zipFile = null;
        }
    }

    static String hostVersion(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(Config.TARGET, 0).versionName;
        } catch (Throwable th) {
            return "?";
        }
    }
}
