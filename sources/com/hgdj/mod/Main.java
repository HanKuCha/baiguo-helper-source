package com.hgdj.mod;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Main extends XposedModule {
    private static final List<String> COST = new ArrayList();
    private static final int DUMP_MAX = 32;

    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam packageLoadedParam) {
        try {
            doPackageLoaded(packageLoadedParam);
        } catch (Throwable th) {
            HookKit.log(Config.TAG, "onPackageLoaded 顶层异常（已吞掉，不影响宿主）", th);
        }
    }

    private void doPackageLoaded(XposedModuleInterface.PackageLoadedParam packageLoadedParam) {
        ClassLoader defaultClassLoader;
        boolean zPrepare;
        if (packageLoadedParam == null) {
            return;
        }
        try {
            String packageName = packageLoadedParam.getPackageName();
            if (Config.TARGET.equals(packageName)) {
                HookKit.init(this);
                HookKit.log(Config.TAG, "Loaded into " + packageName);
                String strCurrentProcName = currentProcName();
                boolean z = strCurrentProcName == null || strCurrentProcName.indexOf(58) < 0;
                long jUptimeMillis = SystemClock.uptimeMillis();
                if (z) {
                    RemoveFeedVideoAds.coreLog(Config.TAG, "装载开始 模块 v4.9 / code 409");
                } else {
                    RemoveFeedVideoAds.coreQuiet(Config.TAG, "装载开始（子进程 " + strCurrentProcName + "）模块 v4.9 / code " + Config.VERSION_CODE);
                }
                try {
                    ClassScanner.writeHeartbeat();
                } catch (Throwable th) {
                }
                ConfigIO.init(appContext());
                Map<String, String> all = ConfigIO.readAll();
                if (all.isEmpty()) {
                    seedDefaults();
                    all = ConfigIO.readAll();
                }
                HookKit.log(Config.TAG, "配置文件 " + ConfigIO.path() + " entries=" + all.size());
                if (!all.isEmpty()) {
                    StringBuilder sb = new StringBuilder("配置内容: ");
                    int i = 0;
                    for (Map.Entry<String, String> entry : all.entrySet()) {
                        int i2 = i + 1;
                        if (i >= DUMP_MAX) {
                            sb.append("...");
                            break;
                        } else {
                            sb.append(entry.getKey()).append('=').append(entry.getValue()).append(' ');
                            i = i2;
                        }
                    }
                    HookKit.log(Config.TAG, sb.toString());
                }
                boolean z2 = get(all, Config.KEY_CLEAN);
                boolean z3 = get(all, Config.KEY_PENDANT);
                boolean z4 = get(all, Config.KEY_STATUSBAR);
                boolean z5 = get(all, Config.KEY_ADS);
                boolean z6 = get(all, Config.KEY_VIP);
                boolean z7 = get(all, Config.KEY_MAX_QUALITY);
                boolean z8 = get(all, Config.KEY_QUICK_ENTRY);
                boolean z9 = get(all, Config.KEY_DIAG);
                boolean z10 = get(all, Config.KEY_HOTFIX);
                boolean z11 = get(all, Config.KEY_DL_LIMIT);
                boolean z12 = z;
                HookKit.log(Config.TAG, "switches: clean=" + z2 + " pendant=" + z3 + " statusbar=" + z4 + " ads=" + z5 + " vip=" + z6 + " maxq=" + z7 + " quick=" + z8 + " diag=" + z9 + " 禁用热更新=" + z10 + " 去下载限制=" + z11);
                try {
                    defaultClassLoader = packageLoadedParam.getDefaultClassLoader();
                } catch (Throwable th2) {
                    defaultClassLoader = null;
                }
                final ClassLoader classLoader = defaultClassLoader;
                if (classLoader == null) {
                    HookKit.log(Config.TAG, "无法获取目标 ClassLoader，跳过全部安装");
                    return;
                }
                ArrayList arrayList = new ArrayList();
                try {
                    zPrepare = ClassScanner.prepare(classLoader, appContext());
                } catch (Throwable th3) {
                    HookKit.log(Config.TAG, "ClassScanner 启动失败 " + th3);
                    zPrepare = false;
                }
                hookFirstResume(classLoader);
                hookPlayPageDisclaimer(classLoader);
                if (zPrepare && !ClassScanner.entryUsable(classLoader)) {
                    ClassScanner.markEntryMissing();
                    HookKit.log(Config.TAG, "设置入口未适配，功能照常加载，将弹窗提示下载最新版");
                }
                if (!zPrepare) {
                    HookKit.log(Config.TAG, "本次不加载功能（待适配，重启后生效）");
                    return;
                }
                if (z10 && !install(HotUpdate.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        HotUpdate.install(classLoader);
                    }
                })) {
                    arrayList.add("禁用热更新");
                }
                if (z9 && !install(DiagProbe.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda9
                    @Override // java.lang.Runnable
                    public final void run() {
                        DiagProbe.install(classLoader);
                    }
                })) {
                    arrayList.add("诊断探针");
                }
                if (z2 && !install(CleanScreen.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        CleanScreen.install(classLoader);
                    }
                })) {
                    arrayList.add("双击清屏");
                }
                if (z3 && !install(HidePendant.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda11
                    @Override // java.lang.Runnable
                    public final void run() {
                        HidePendant.install(classLoader);
                    }
                })) {
                    arrayList.add("隐藏福袋+商城");
                }
                if (z4 && !install(HideStatusBar.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda12
                    @Override // java.lang.Runnable
                    public final void run() {
                        HideStatusBar.install(classLoader);
                    }
                })) {
                    arrayList.add("自动隐藏状态栏");
                }
                if (z5) {
                    if (!install(RemoveFeedVideoAds.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda13
                        @Override // java.lang.Runnable
                        public final void run() {
                            RemoveFeedVideoAds.install(classLoader);
                        }
                    })) {
                        arrayList.add("去除视频流广告");
                    }
                    if (!install(OneStopAd.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda14
                        @Override // java.lang.Runnable
                        public final void run() {
                            OneStopAd.install(classLoader);
                        }
                    })) {
                        arrayList.add("一站式短剧广告");
                    }
                    if (!install(AdGate.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda15
                        @Override // java.lang.Runnable
                        public final void run() {
                            AdGate.install(classLoader);
                        }
                    })) {
                        arrayList.add("广告总闸");
                    }
                }
                if (z11 && !install(DlNoLimit.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda16
                    @Override // java.lang.Runnable
                    public final void run() {
                        DlNoLimit.install(classLoader);
                    }
                })) {
                    arrayList.add("去除下载限制");
                }
                PlaySpeed.setAppContext(appContext());
                if (!install(PlaySpeed.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda17
                    @Override // java.lang.Runnable
                    public final void run() {
                        PlaySpeed.install(classLoader);
                    }
                })) {
                    arrayList.add("播放倍速");
                }
                if (z6 && !install(UnlockVip.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda3
                    @Override // java.lang.Runnable
                    public final void run() {
                        UnlockVip.install(classLoader);
                    }
                })) {
                    arrayList.add("解除VIP");
                }
                if (z7 && !install(ForceMaxQuality.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        ForceMaxQuality.install(classLoader);
                    }
                })) {
                    arrayList.add("强制指定画质");
                }
                if (!install(HideCustom.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        HideCustom.install(classLoader);
                    }
                })) {
                    arrayList.add("自定义隐藏控件");
                }
                if (!install(DensityScale.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        DensityScale.install(classLoader);
                    }
                })) {
                    arrayList.add("显示缩放(DPI)");
                }
                if (z8 && !install(QuickEntry.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda7
                    @Override // java.lang.Runnable
                    public final void run() {
                        QuickEntry.install(classLoader);
                    }
                })) {
                    arrayList.add("长按底栏快捷入口");
                }
                boolean zInstall = install(InjectSettings.NAME, new Runnable() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda8
                    @Override // java.lang.Runnable
                    public final void run() {
                        InjectSettings.install(classLoader);
                    }
                });
                if (!zInstall) {
                    arrayList.add("设置入口注入");
                }
                HookKit.log(Config.TAG, "安装流程结束");
                String str = "安装结束" + (arrayList.isEmpty() ? "（全部成功）" : " 失败项=" + arrayList) + " · 装载耗时 " + (SystemClock.uptimeMillis() - jUptimeMillis) + "ms · 最慢：" + slowestTop3();
                if (z12) {
                    RemoveFeedVideoAds.coreLog(Config.TAG, str);
                } else {
                    RemoveFeedVideoAds.coreQuiet(Config.TAG, str);
                }
                report(arrayList, zInstall);
            }
        } catch (Throwable th4) {
        }
    }

    private static String currentProcName() {
        Class<?> cls = Class.forName("android.app.ActivityThread");
        Object objInvoke = cls.getMethod("getProcessName", new Class[0]).invoke(cls.getMethod("currentActivityThread", new Class[0]).invoke(null, new Object[0]), new Object[0]);
        if ((objInvoke instanceof String) && ((String) objInvoke).length() > 0) {
            return (String) objInvoke;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream("/proc/self/cmdline");
            byte[] bArr = new byte[128];
            int i = fileInputStream.read(bArr);
            fileInputStream.close();
            if (i > 0) {
                int i2 = 0;
                while (i2 < i && bArr[i2] != 0) {
                    i2++;
                }
                return new String(bArr, 0, i2, "UTF-8");
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private boolean install(String str, Runnable runnable) {
        long jUptimeMillis = SystemClock.uptimeMillis();
        try {
            runnable.run();
            record(str, SystemClock.uptimeMillis() - jUptimeMillis);
            HookKit.log(Config.TAG, str + " 安装完成");
            return true;
        } catch (Throwable th) {
            record(str, SystemClock.uptimeMillis() - jUptimeMillis);
            HookKit.log(Config.TAG, str + " 安装失败（已隔离）", th);
            return false;
        }
    }

    private static void record(String str, long j) {
        try {
            List<String> list = COST;
            if (list.size() < 40) {
                list.add(j + "ms " + str);
            }
        } catch (Throwable th) {
        }
    }

    private static String slowestTop3() {
        try {
            ArrayList arrayList = new ArrayList(COST);
            Collections.sort(arrayList, new Comparator<String>() { // from class: com.hgdj.mod.Main.1
                @Override // java.util.Comparator
                public int compare(String str, String str2) {
                    return msOf(str2) - msOf(str);
                }

                private int msOf(String str) {
                    int iIndexOf = str.indexOf("ms ");
                    if (iIndexOf > 0) {
                        try {
                            return Integer.parseInt(str.substring(0, iIndexOf));
                        } catch (Throwable th) {
                            return 0;
                        }
                    }
                    return 0;
                }
            });
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arrayList.size() && i < 3; i++) {
                if (i > 0) {
                    sb.append(" | ");
                }
                sb.append((String) arrayList.get(i));
            }
            return sb.length() == 0 ? "（无）" : sb.toString();
        } catch (Throwable th) {
            return "（统计失败）";
        }
    }

    private boolean get(Map<String, String> map, String str) {
        return get(map, str, Config.def(str));
    }

    private boolean get(Map<String, String> map, String str, boolean z) {
        if (map == null || !map.containsKey(str)) {
            return z;
        }
        try {
            return ConfigIO.getBoolean(map, str, z);
        } catch (Throwable th) {
            return z;
        }
    }

    private static void seedDefaults() {
        try {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            for (Config.Item item : Config.ITEMS) {
                linkedHashMap.put(item.key, String.valueOf(Config.def(item.key)));
            }
            linkedHashMap.put(Config.KEY_HIDE_CUSTOM, Config.SPONSOR_CODE);
            linkedHashMap.put(Config.KEY_QUICK_ENTRY, String.valueOf(Config.def(Config.KEY_QUICK_ENTRY)));
            linkedHashMap.put(Config.KEY_HOTFIX, String.valueOf(Config.def(Config.KEY_HOTFIX)));
            linkedHashMap.put(Config.KEY_DIAG, String.valueOf(Config.def(Config.KEY_DIAG)));
            linkedHashMap.put(Config.KEY_DL_LIMIT, String.valueOf(Config.def(Config.KEY_DL_LIMIT)));
            linkedHashMap.put(Config.KEY_DPI, "100");
            ConfigIO.writeAll(linkedHashMap);
            HookKit.log(Config.TAG, "首次运行：已按 Config.def() 写入推荐默认值");
        } catch (Throwable th) {
            HookKit.log(Config.TAG, "写默认配置失败 " + th);
        }
    }

    private void hookPlayPageDisclaimer(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity");
            if (clsLoadClass == null) {
                HookKit.log(Config.TAG, "未找到播放页，免责声明将不触发");
            } else {
                HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        Main.lambda$hookPlayPageDisclaimer$16(obj, obj2, list);
                    }
                });
            }
        } catch (Throwable th) {
            HookKit.log(Config.TAG, "hookPlayPageDisclaimer 失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookPlayPageDisclaimer$16(Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            ClassScanner.maybeShowDisclaimer((Activity) obj);
        }
    }

    private void hookFirstResume(final ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.app.Activity");
            if (clsLoadClass == null) {
                return;
            }
            HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.Main$$ExternalSyntheticLambda0
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    Main.lambda$hookFirstResume$17(classLoader, obj, obj2, list);
                }
            });
        } catch (Throwable th) {
            HookKit.log(Config.TAG, "hookFirstResume 失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookFirstResume$17(ClassLoader classLoader, Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            Activity activity = (Activity) obj;
            ClassScanner.recheckVersion(classLoader);
            ClassScanner.showUiIfNeeded(activity);
            ClassScanner.scheduleDisclaimer(activity);
            ClassScanner.maybeShowEntryHint(activity);
        }
    }

    private void report(final List<String> list, final boolean z) {
        final Context contextAppContext = appContext();
        if (contextAppContext == null) {
            return;
        }
        final String strHostVersion = hostVersion(contextAppContext);
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.hgdj.mod.Main.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    boolean z2 = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_TOAST_ON_LOAD, Config.def(Config.KEY_TOAST_ON_LOAD));
                    if (list.isEmpty()) {
                        if (z2) {
                            Toast.makeText(contextAppContext, "白果助手 v4.9 已生效（适配红果 7.3.9.32，当前 " + strHostVersion + "）", 1).show();
                        }
                    } else {
                        StringBuilder sb = new StringBuilder();
                        Iterator it = list.iterator();
                        while (it.hasNext()) {
                            sb.append(" · ").append((String) it.next());
                        }
                        HookKit.log(Config.TAG, "部分功能未安装: " + ((Object) sb) + "（建议在红果设置页 → 白果助手 → 重新搜索）");
                    }
                } catch (Throwable th) {
                    HookKit.log(Config.TAG, "安装结果报告失败 " + th);
                }
            }
        });
    }

    private static String hostVersion(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(Config.TARGET, 0).versionName;
        } catch (Throwable th) {
            return "?";
        }
    }

    private static Context appContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
        } catch (Throwable th) {
            return null;
        }
    }
}
