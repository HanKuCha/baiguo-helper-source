package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.ArrayMap;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;


public final class ClassScanner {
    private static final String CACHE_FILE = "hgdj_mod_classes.conf";
    private static final String DISCLAIMER_PAGE_SUFFIX = "MainFragmentActivity";
    private static final long DISCLAIMER_WAIT_MS = 15000;
    public static final String HEARTBEAT_PATH = "/sdcard/Android/media/com.phoenix.read/hgdj_heartbeat.conf";
    private static final String IAD_AVAILABLE_CFG = "com.bytedance.tomato.api.settings.IAdAvailableConfig";
    private static final String QUALITY_RES_CLS = "com.ss.ttvideoengine.Resolution";
    private static final String SERIES_AD_SCENE = "com.bytedance.tomato.onestop.seriesad.sdk.api.core.model.SeriesAdScene";
    private static final String SPEED_CTRL_SIG_PARAM = "com.dragon.read.component.shortvideo.ssbiz.playback.PlaybackControlSource";
    private static volatile String sAgreedVersion;
    private static volatile List<String> sAllNames;
    private static volatile boolean sAwaitDisclaimer;
    private static volatile String sCachedHostVersion;
    private static volatile String sCurrentHostVersion;
    private static volatile boolean sDisclaimerDisabled;
    private static volatile long sDisclaimerFirstSeen;
    private static volatile boolean sDisclaimerScheduled;
    private static volatile boolean sDisclaimerShown;
    private static volatile boolean sDisclaimerWaitLogged;
    private static volatile int sDone;
    private static volatile boolean sEntryHintShown;
    private static volatile boolean sEntryMissing;
    private static volatile boolean sLoaded;
    private static volatile boolean sResultShown;
    private static volatile boolean sScanRequested;
    private static volatile boolean sScanning;
    private static volatile boolean sShownSuccess;
    private static volatile int sTotal;
    private static volatile boolean sUiShown;
    private static volatile boolean sVersionCheckPending;
    private static volatile boolean sVersionRechecked;
    private static volatile String sCurrentLabel = Config.SPONSOR_CODE;
    private static final Map<String, String> sResolved = new LinkedHashMap();
    private static volatile List<String> sFailedLabels = new ArrayList();
    private static volatile List<String> sSuccessLabels = new ArrayList();
    private static final Set<String> sRejected = new HashSet();
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final String DANMAKU_KNOWN = "com.ixigua.common.meteor.view.DanmakuView";
    public static final Target[] TARGETS = {new Target("clean.gesture", "双击清屏·手势层", "com.dragon.read.component.shortvideo.impl.shortserieslayer.speed.VideoGestureDetectLayout", false, true), new Target("clean.touch", "双击清屏·触摸容器", "com.dragon.read.component.shortvideo.impl.view.ContainerTouchListenView", false, true), new Target("clean.center", "双击清屏·中央层", "wp4.e", true, true), new Target("clean.dbltap", "双击清屏·双击实现", "e55.h", true, true), new Target("clean.surface", "双击清屏·视频层基类", "android.view.SurfaceView", false, false), new Target("clean.texture", "双击清屏·视频层基类2", "android.view.TextureView", false, false), new Target("clean.recycler", "双击清屏·列表容器", "androidx.recyclerview.widget.RecyclerView", false, false), new Target("clean.viewpager2", "双击清屏·翻页容器", "androidx.viewpager2.widget.ViewPager2", false, false), new Target("clean.viewpager", "双击清屏·翻页容器2", "androidx.viewpager.widget.ViewPager", false, false), new Target("clean.gesturedetector", "双击清屏·手势基类", "android.view.GestureDetector", false, false), new Target("clean.danmaku", "双击清屏·弹幕层", DANMAKU_KNOWN, false, false), new Target("maxq.engine", "强制画质·引擎层", "com.ss.ttvideoengine.TTVideoEngine", false, false), new Target("maxq.entry", "强制画质·红果入口", "e65.w", true, false), new Target("maxq.impl", "强制画质·引擎实现", "com.ss.ttvideoengine.TTVideoEngineImpl", false, false), new Target("pendant.yf6", "隐藏福袋·事件分发器", "yf6.m", true, true), new Target("pendant.gb6", "隐藏福袋·兼容名（gb6.m）", "gb6.m", true, false, null, true), new Target("pendant.f1", "隐藏福袋·展示入口", "com.dragon.read.goldcoinbox.pendant.video.f1", false, true), new Target("pendant.pps", "隐藏福袋·服务入口", "com.bytedance.ug.sdk.novel.pendant.PlanPendantServiceImpl", false, true), new Target("pendant.mine", "隐藏商城·赚钱Tab绑定", "com.dragon.read.pages.main.m", false, true), new Target("sb.play", "状态栏·短剧播放页", "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity", false, true), new Target("sb.titlebar", "状态栏·标题栏", "com.dragon.read.component.seriessdk.ui.titlebar.CommonTitleBar", false, false, new String[]{"com.dragon.read.component.seriestool.ui.titlebar.CommonTitleBar"}, false), new Target("sb.util", "状态栏·高度工具", "com.dragon.read.base.ui.util.StatusBarUtil", false, false), new Target("ads.manager", "去广告·老广告管理器", "com.dragon.read.ad.feeddraw.FeedDrawAdManager", false, false), new Target("ads.patchcfg", "去广告·短剧贴片开关", "com.dragon.read.base.ssconfig.model.SeriesPatchAdConfig", false, false), new Target("ads.patchview", "去广告·贴片广告展示口", "com.dragon.read.component.shortvideo.impl.inject.view.l4", false, false), new Target("ads.onestop.munion", "去广告·一站式宿主(联盟)", "com.dragon.read.ad.onestop.munion.adapter.MUnionSeriesAdSdkHostAdapter", false, false), new Target("ads.onestop.sdk", "去广告·一站式宿主(SDK)", "com.dragon.read.ad.onestop.seriessdk.adapter.j", true, false), new Target("ads.privilege", "去广告·短剧免广权益", "com.dragon.read.ad.shortseries.privilege.b", true, false), new Target("speed.ctrl", "倍速·控制接口", "ba5.c", false, false), new Target("speed.smart", "倍速·智能面板档位表", "com.dragon.read.kmp.smartspeed.SmartSpeedPanelsKt", false, false), new Target("speed.opt", "倍速·档位配置入口", "com.dragon.read.component.shortvideo.impl.config.PlayerControlPanelOpt$a", false, false), new Target("speed.layout", "倍速·标题栏倍速控件", "com.dragon.read.component.seriessdk.ui.titlebar.VideoSpeedLayout", false, false), new Target("speed.panelitem", "倍速·面板档位行(可读外层)", "com.dragon.read.component.shortvideo.impl.moredialog.ShortSeriesMorePanelDialogV2$h", true, false), new Target("speed.panelitem2", "倍速·面板档位行(混淆外层)", "com.dragon.read.component.shortvideo.impl.moredialog.f$e", true, false), new Target("speed.actionc0", "倍速·面板档位列表构建", "com.dragon.read.component.shortvideo.impl.moredialog.action.c0", true, false), new Target("hotfix.svc", "热更新·红果初始化服务", "com.dragon.read.base.hotfix.ReparoHotFixInitServiceImpl", false, false), new Target("hotfix.cfg", "热更新·红果配置实现", "com.dragon.read.base.hotfix.ReparoHotFixInitServiceImpl$c", false, false), new Target("hotfix.base", "热更新·Reparo 配置基类", "com.bytedance.reparo.IReparoConfig", false, false), new Target("hotfix.facade", "热更新·Reparo 门面", "com.bytedance.reparo.g", true, false), new Target("vip.mgr", "解除VIP·判断入口", "com.dragon.read.component.biz.impl.NsVipImpl", false, true), new Target("ads.gate", "去广告·位置级总闸", "tc3.a", true, false), new Target("set.activity", "设置入口·设置页", "com.dragon.read.component.biz.impl.mine.settings.SettingsActivity", false, true), new Target("set.itembase", "设置入口·设置项基类", "gc6.e", true, true), new Target("set.callback", "设置入口·点击回调", "gc6.a", true, true), new Target("pendant.dispatch", "隐藏福袋·分发器(结构)", "yf6.m", true, true), new Target("pendant.main", "隐藏商城·赚钱Tab(结构)", "com.dragon.read.pages.main.m", false, true), new Target("adg.tomato", "广告总闸·番茄配置视图(结构)", "p13.a", true, false), new Target("vip.paymgr", "解VIP·短剧购买管理器(结构)", "ma4.q3", true, true), new Target("vip.paycmd", "解VIP·短剧付费判定(结构)", "w65.c", true, true), new Target("speed.ctrl2", "倍速·控制接口(结构)", "ba5.c", true, false), new Target("speed.util", "倍速·工具类(结构)", "ba5.n", true, false)};
    static final String[] FEATURES = {"白果助手入口", "双击清屏", "自动隐藏状态栏", "强制指定画质", "去除视频流广告", "播放倍速", "禁用热更新", "解除 VIP", "隐藏福袋 / 商城", "其它"};
    static final String[][] RUNTIME_FEATURES = {new String[]{"隐藏控件 · 自定义（单个控件）", "运行时按 id / 位置规则认控件，不写死任何类名"}, new String[]{"隐藏控件 · 整块区域", "顶栏 / 点赞栏 / 底栏 / 文案，按控件在屏幕上的位置分区"}, new String[]{"隐藏控件 · 同类控件", "按「区域 + 控件类」动态匹配，文案变了也命中"}, new String[]{"清屏保留 · 弹幕 / 播放按钮 / 长按倍速提示", "运行时按控件特征识别"}, new String[]{"长按底栏「我的」→ 白果助手", "运行时按底栏结构动态挂长按，不依赖类名"}, new String[]{"隐藏桌面图标 / 诊断模式 / 强制刷新", "模块侧功能，跟宿主无关"}};
    private static final Map<String, String> sHow = new LinkedHashMap();
    private static volatile int sHasCache = -1;
    private static final String[] SETTINGS_CANDIDATES = {"com.dragon.read.component.biz.impl.mine.settings.SettingsActivity", "com.dragon.read.ui.menu.settings.SettingsActivity"};
    private static final String[] SETTINGS_EXCLUDE = {"Kmp", "Root", "Notification", "Push", "Speed", "Audio", "Account", "Skin", "Privacy", "About", "Feedback", "Customer"};
    private static final String[] CACHE_PATHS = {"/sdcard/Android/media/com.phoenix.read/hgdj_mod_classes.conf", "/data/data/com.phoenix.read/no_backup/hgdj_mod_classes.conf"};

    private ClassScanner() {
    }

    public static final class Target {
        public final String[] backup;
        public final String key;
        public final String known;
        public final String label;
        public final boolean required;
        public volatile String resolved;
        public final boolean shortName;
        public final boolean spare;

        Target(String str, String str2, String str3, boolean z, boolean z2) {
            this(str, str2, str3, z, z2, null, false);
        }

        Target(String str, String str2, String str3, boolean z, boolean z2, String[] strArr, boolean z3) {
            this.key = str;
            this.label = str2;
            this.known = str3;
            this.backup = strArr;
            this.shortName = z;
            this.required = z2;
            this.spare = z3;
        }

        String[] candidates() {
            String[] strArr = this.backup;
            if (strArr == null || strArr.length == 0) {
                return new String[]{this.known};
            }
            String[] strArr2 = new String[strArr.length + 1];
            strArr2[0] = this.known;
            System.arraycopy(strArr, 0, strArr2, 1, strArr.length);
            return strArr2;
        }
    }

    static String featureDepend(String str) {
        if (str == null) {
            return Config.SPONSOR_CODE;
        }
        if ("白果助手入口".equals(str)) {
            return "真依赖：3 个类缺一个，「白果助手」入口就不出现";
        }
        if ("双击清屏".equals(str)) {
            return "主体运行时动态识别；只用到弹幕层，缺了仅影响「清屏保留弹幕」";
        }
        if ("自动隐藏状态栏".equals(str)) {
            return "有运行时兜底，缺了自动降级判断";
        }
        if ("强制指定画质".equals(str)) {
            return "有运行时兜底，缺了会用备选入口";
        }
        if ("去除视频流广告".equals(str)) {
            return "位置级总闸(AdGate) 按结构特征 + 稳定全名双路工作；贴片 / 商品卡 / 卡片页按稳定全名工作；一站式广告的两个混淆短名走动态特征匹配。这里失败 = 红果可能换了类名（AdGate 的其余拦截点仍生效）";
        }
        if ("播放倍速".equals(str)) {
            return "混淆短名项走结构特征匹配（不看类名），可读项走「按类名后缀」；找不到都会退回写死的已知名，功能本身有兜底";
        }
        if ("禁用热更新".equals(str)) {
            return "Reparo 门面走动态特征匹配（按方法签名，不看类名）；找不到只影响兜底那一层，总闸（enable）和拉补丁入口仍按稳定全名工作";
        }
        if ("解除 VIP".equals(str)) {
            return "功能按写死的稳定全名工作；这里失败=红果可能换了类名";
        }
        if (!"隐藏福袋 / 商城".equals(str)) {
            return Config.SPONSOR_CODE;
        }
        return "功能按写死的类名工作（gb6/yf6 是混淆名，最容易跨版本漂移）";
    }

    static String shortCls(String str) {
        if (str == null) {
            return Config.SPONSOR_CODE;
        }
        try {
            if (str.length() <= 34) {
                return str;
            }
            int iLastIndexOf = str.lastIndexOf(46);
            if (iLastIndexOf >= 0) {
                str = str.substring(iLastIndexOf + 1);
            }
            if (str.length() > 20) {
                str = str.substring(str.length() - 20);
            }
            return "…" + str;
        } catch (Throwable th) {
            return Config.SPONSOR_CODE;
        }
    }

    static String featureOf(String str) {
        if (str == null) {
            return "其它";
        }
        if (str.startsWith("set.")) {
            return "白果助手入口";
        }
        if (str.startsWith("clean.")) {
            return "双击清屏";
        }
        if (str.startsWith("sb.")) {
            return "自动隐藏状态栏";
        }
        if (str.startsWith("maxq.")) {
            return "强制指定画质";
        }
        if (str.startsWith("ads.")) {
            return "去除视频流广告";
        }
        if (str.startsWith("speed.")) {
            return "播放倍速";
        }
        if (str.startsWith("hotfix.")) {
            return "禁用热更新";
        }
        if (str.startsWith("vip.")) {
            return "解除 VIP";
        }
        if (str.startsWith("pendant.")) {
            return "隐藏福袋 / 商城";
        }
        return str.startsWith("adg.") ? "去除视频流广告" : "其它";
    }

    static String howOf(String str) {
        String str2;
        if (str == null || (str2 = sHow.get(str)) == null || str2.isEmpty()) {
            return null;
        }
        return str2;
    }

    static boolean howIsDynamic(String str) {
        return str != null && str.startsWith("动态");
    }

    static int[] featureStat(String str) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        for (Target target : TARGETS) {
            if (featureOf(target.key).equals(str)) {
                if (target.resolved != null) {
                    i++;
                    i2++;
                    if (howIsDynamic(howOf(target.key))) {
                        i3++;
                    }
                } else if (target.spare) {
                    i5++;
                } else {
                    i++;
                    i4++;
                }
            }
        }
        return new int[]{i, i2, i3, i4, i5};
    }

    static List<String> spareMissLabels() {
        ArrayList arrayList = new ArrayList();
        for (Target target : TARGETS) {
            if (target.spare && target.resolved == null) {
                arrayList.add(target.label + "（" + target.known + "）");
            }
        }
        return arrayList;
    }

    public static String pick(String str, String str2) {
        try {
            if (!sLoaded) {
                loadCache();
            }
            String str3 = sResolved.get(str);
            if (str3 != null && !str3.isEmpty() && !"-".equals(str3)) {
                return str3;
            }
            if (sRejected.contains(str)) {
                return null;
            }
        } catch (Throwable th) {
        }
        return str2;
    }

    public static String get(String str) {
        if (!sLoaded) {
            loadCache();
        }
        String str2 = sResolved.get(str);
        if (str2 != null) {
            return str2;
        }
        if (sRejected.contains(str)) {
            return null;
        }
        for (Target target : TARGETS) {
            if (target.key.equals(str)) {
                return target.known;
            }
        }
        return null;
    }

    public static boolean settingsReady() {
        return (get("set.activity") == null || get("set.itembase") == null || get("set.callback") == null) ? false : true;
    }

    
    
    
    
    
    
    public static boolean hasCache() {
        int i = sHasCache;
        ?? r1 = 0;
        r1 = 0;
        r1 = 0;
        if (i >= 0) {
            return i == 1;
        }
        try {
            File fileCacheFile = cacheFile();
            if (fileCacheFile != null && fileCacheFile.exists()) {
                r1 = 1;
            }
        } catch (Throwable th) {
        }
        sHasCache = r1;
        return r1;
    }

    private static void invalidateHasCache() {
        sHasCache = -1;
    }

    public static synchronized boolean prepare(ClassLoader classLoader) {
        return prepare(classLoader, null);
    }

    
    
    
    
    
    
    
    
    public static synchronized boolean prepare(ClassLoader classLoader, Context context) {
        boolean z;
        boolean z2;
        loadCache();
        if (context != null) {
            sCurrentHostVersion = hostVersion(context);
        }
        if (sCurrentHostVersion == null || sCurrentHostVersion.isEmpty()) {
            hostVersionSafe();
        }
        if (sCurrentHostVersion == null || sCurrentHostVersion.isEmpty()) {
            sVersionCheckPending = true;
            HookKit.log(2, ClassScannerTag(), "版本检查: 暂未取到当前宿主版本，挂起并在首个页面就绪后补检（缓存版本=" + sCachedHostVersion + "）");
        } else {
            if (sCachedHostVersion == null || sCachedHostVersion.isEmpty()) {
                HookKit.log(2, ClassScannerTag(), "缓存无版本记录，补做一次适配（当前=" + sCurrentHostVersion + "）");
                clearCache();
                loadCache();
                z = true;
            } else if (!sCachedHostVersion.equals(sCurrentHostVersion)) {
                HookKit.log(2, ClassScannerTag(), "宿主版本变化 " + sCachedHostVersion + " -> " + sCurrentHostVersion + "，清除缓存并自动重新适配");
                clearCache();
                loadCache();
                z = true;
            } else {
                HookKit.log(2, ClassScannerTag(), "版本检查通过: 缓存=" + sCachedHostVersion + " 当前=" + sCurrentHostVersion);
            }
            readDisclaimerDisabled();
            if (sAgreedVersion == null && sAgreedVersion.equals("4.9")) {
                z2 = true;
            } else {
                z2 = false;
            }
            if (z2 && !sDisclaimerDisabled) {
                sAwaitDisclaimer = true;
                HookKit.log(2, ClassScannerTag(), "等待确认使用协议（已确认=" + sAgreedVersion + "，当前=4.9）：本次不加载功能，同意后再适配");
                return false;
            }
            if (hasCache()) {
                HookKit.log(2, ClassScannerTag(), "已有适配缓存，直接加载功能（设置入口可用=" + settingsReady() + "）");
                return true;
            }
            if (sScanRequested) {
                return false;
            }
            if (z) {
                sAwaitDisclaimer = false;
                startScan(classLoader);
                return false;
            }
            startScan(classLoader);
            return false;
        }
        z = false;
        readDisclaimerDisabled();
        if (sAgreedVersion == null) {
            z2 = false;
        } else {
            z2 = false;
        }
        if (z2) {
        }
        if (hasCache()) {
            HookKit.log(2, ClassScannerTag(), "已有适配缓存，直接加载功能（设置入口可用=" + settingsReady() + "）");
            return true;
        }
        if (sScanRequested) {
            return false;
        }
        if (z) {
            sAwaitDisclaimer = false;
            startScan(classLoader);
            return false;
        }
        startScan(classLoader);
        return false;
    }

    public static synchronized void recheckVersion(ClassLoader classLoader) {
        boolean z;
        if (sVersionRechecked) {
            return;
        }
        String strHostVersionSafe = hostVersionSafe();
        if (strHostVersionSafe != null && !strHostVersionSafe.isEmpty()) {
            sVersionRechecked = true;
            sVersionCheckPending = false;
            if (sCachedHostVersion == null || sCachedHostVersion.isEmpty()) {
                if (!sResolved.isEmpty()) {
                    HookKit.log(2, ClassScannerTag(), "补检: 缓存无版本记录，补做一次适配（当前=" + strHostVersionSafe + "）");
                    z = true;
                } else {
                    z = false;
                }
            } else if (!sCachedHostVersion.equals(strHostVersionSafe)) {
                HookKit.log(2, ClassScannerTag(), "补检发现宿主版本变化 " + sCachedHostVersion + " -> " + strHostVersionSafe + "，清除缓存并自动重新适配");
                z = true;
            } else {
                HookKit.log(2, ClassScannerTag(), "版本检查通过（延迟补检）: 缓存=" + sCachedHostVersion + " 当前=" + strHostVersionSafe);
                z = false;
            }
            if (z) {
                readDisclaimerDisabled();
                if (!sDisclaimerDisabled && (sAgreedVersion == null || !sAgreedVersion.equals("4.9"))) {
                    sAwaitDisclaimer = true;
                    HookKit.log(2, ClassScannerTag(), "补检: 本模块版本尚未确认使用协议，先弹协议，暂不重扫");
                    return;
                }
                clearCache();
                loadCache();
                sAwaitDisclaimer = false;
                sEntryMissing = false;
                sEntryHintShown = false;
                sUiShown = false;
                sShownSuccess = false;
                startScan(classLoader);
                toastLater("检测到红果版本变化（" + strHostVersionSafe + "），已清除旧适配缓存并开始重新适配，请重启红果短剧后生效");
            }
        }
    }

    private static void toastLater(final String str) {
        try {
            H.postDelayed(new Runnable() { // from class: com.hgdj.mod.ClassScanner.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Activity activity = ClassScanner.topActivity();
                        if (activity == null) {
                            return;
                        }
                        Toast.makeText(activity, str, 1).show();
                    } catch (Throwable th) {
                    }
                }
            }, 1200L);
        } catch (Throwable th) {
        }
    }

    
    public static void startScan(final ClassLoader classLoader) {
        if (sScanRequested) {
            return;
        }
        sScanRequested = true;
        HookKit.log(2, ClassScannerTag(), "开始特征扫描（本次不加载功能）");
        new Thread(new Runnable() { // from class: com.hgdj.mod.ClassScanner.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ClassScanner.doScan(classLoader);
                } catch (Throwable th) {
                    try {
                        HookKit.log(2, ClassScanner.ClassScannerTag(), "扫描异常 " + th);
                    } finally {
                        boolean unused = ClassScanner.sScanning = false;
                    }
                }
            }
        }, "hgdj-scan").start();
    }

    private static void readDisclaimerDisabled() {
        try {
            Map<String, String> all = ConfigIO.readAll();
            sDisclaimerDisabled = ConfigIO.getBoolean(all, Config.KEY_DISCLAIMER_DISABLED, Config.def(Config.KEY_DISCLAIMER_DISABLED));
            sAgreedVersion = all.get(Config.KEY_DISCLAIMER_VERSION);
        } catch (Throwable th) {
            sDisclaimerDisabled = Config.def(Config.KEY_DISCLAIMER_DISABLED);
            sAgreedVersion = null;
        }
    }

    
    public static void markDisclaimerAgreed() {
        try {
            Map<String, String> all = ConfigIO.readAll();
            all.put(Config.KEY_DISCLAIMER_VERSION, "4.9");
            ConfigIO.writeAll(all);
            sAgreedVersion = "4.9";
            HookKit.log(2, ClassScannerTag(), "已记录协议确认版本 = 4.9");
        } catch (Throwable th) {
            HookKit.log(2, ClassScannerTag(), "记录协议确认版本失败 " + th);
        }
    }

    public static void clearCache() {
        sResolved.clear();
        sRejected.clear();
        sLoaded = false;
        sScanRequested = false;
        sCachedHostVersion = null;
        sResultShown = false;
        for (String str : CACHE_PATHS) {
            try {
                File file = new File(str);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Throwable th) {
            }
        }
        invalidateHasCache();
    }

    
    public static String ClassScannerTag() {
        return "ClassScanner";
    }

    
    public static void doScan(ClassLoader classLoader) {
        String str;
        String strFindQualityEngineImpl;
        String str2;
        boolean z = true;
        sScanning = true;
        sDone = 0;
        int i = 0;
        for (Target target : TARGETS) {
            if (!target.spare) {
                i++;
            }
        }
        sTotal = i;
        int i2 = 2;
        if (sCurrentHostVersion == null || sCurrentHostVersion.isEmpty()) {
            hostVersionSafe();
            HookKit.log(2, ClassScannerTag(), "扫描时补取宿主版本 = " + sCurrentHostVersion);
        }
        sFailedLabels = new ArrayList();
        sSuccessLabels = new ArrayList();
        Target[] targetArr = TARGETS;
        int length = targetArr.length;
        int i3 = 0;
        while (true) {
            str = null;
            if (i3 >= length) {
                break;
            }
            Target target2 = targetArr[i3];
            sResolved.remove(target2.key);
            sHow.remove(target2.key);
            target2.resolved = null;
            i3++;
        }
        Map<String, String> map = sResolved;
        map.remove("set.entry_method");
        map.remove("maxq.entry_method");
        sRejected.clear();
        Target[] targetArr2 = TARGETS;
        int length2 = targetArr2.length;
        int i4 = 0;
        List<String> listEnumerateClassNames = null;
        while (i4 < length2) {
            Target target3 = targetArr2[i4];
            sCurrentLabel = featureOf(target3.key) + " · " + target3.label;
            if (!"set.activity".equals(target3.key)) {
                strFindQualityEngineImpl = null;
                str2 = null;
            } else {
                strFindQualityEngineImpl = findSettingsActivity(classLoader);
                if (strFindQualityEngineImpl == null) {
                    str2 = null;
                } else {
                    String strFindListBuilderMethod = findListBuilderMethod(classLoader, strFindQualityEngineImpl);
                    str2 = "动态：设置页候选 + 列表方法探测";
                    if (strFindListBuilderMethod == null) {
                        strFindQualityEngineImpl = str;
                    } else {
                        sResolved.put("set.entry_method", strFindListBuilderMethod);
                        HookKit.log(i2, ClassScannerTag(), "设置入口: " + strFindQualityEngineImpl + " 方法=" + strFindListBuilderMethod);
                    }
                }
            }
            String str3 = "兜底：已知短名（结构校验通过）";
            String str4 = "动态：全表特征匹配";
            if (strFindQualityEngineImpl == null && "set.itembase".equals(target3.key)) {
                Map<String, String> map2 = sResolved;
                String strItemBaseFromSignature = itemBaseFromSignature(classLoader, map2.get("set.activity"), map2.get("set.entry_method"));
                if (strItemBaseFromSignature != null && !isItemBase(classLoader, strItemBaseFromSignature)) {
                    strItemBaseFromSignature = null;
                }
                if (strItemBaseFromSignature != null) {
                    str2 = "动态：泛型签名提取";
                }
                if (strItemBaseFromSignature == null && exists(classLoader, target3.known) && isItemBase(classLoader, target3.known)) {
                    strItemBaseFromSignature = target3.known;
                } else {
                    str3 = str2;
                }
                if (strItemBaseFromSignature != null) {
                    strFindQualityEngineImpl = strItemBaseFromSignature;
                    str2 = str3;
                } else {
                    if (listEnumerateClassNames == null) {
                        listEnumerateClassNames = enumerateClassNames(classLoader);
                    }
                    String strMatchByTrait = matchByTrait(classLoader, target3.key, listEnumerateClassNames);
                    strFindQualityEngineImpl = strMatchByTrait;
                    str2 = strMatchByTrait != null ? "动态：全表特征匹配" : str3;
                }
                if (strFindQualityEngineImpl != null) {
                    HookKit.log(i2, ClassScannerTag(), "设置项基类 -> " + strFindQualityEngineImpl);
                }
            } else if (strFindQualityEngineImpl == null && "set.callback".equals(target3.key)) {
                String strCallbackFromItemBase = callbackFromItemBase(classLoader, sResolved.get("set.itembase"));
                if (strCallbackFromItemBase != null && !isItemCallback(classLoader, strCallbackFromItemBase)) {
                    strCallbackFromItemBase = null;
                }
                if (strCallbackFromItemBase != null) {
                    str2 = "动态：字段类型（基类 .n）";
                }
                if (strCallbackFromItemBase == null && exists(classLoader, target3.known) && isItemCallback(classLoader, target3.known)) {
                    strCallbackFromItemBase = target3.known;
                } else {
                    str3 = str2;
                }
                if (strCallbackFromItemBase != null) {
                    strFindQualityEngineImpl = strCallbackFromItemBase;
                    str2 = str3;
                } else {
                    if (listEnumerateClassNames == null) {
                        listEnumerateClassNames = enumerateClassNames(classLoader);
                    }
                    String strMatchByTrait2 = matchByTrait(classLoader, target3.key, listEnumerateClassNames);
                    strFindQualityEngineImpl = strMatchByTrait2;
                    str2 = strMatchByTrait2 != null ? "动态：全表特征匹配" : str3;
                }
                if (strFindQualityEngineImpl != null) {
                    HookKit.log(i2, ClassScannerTag(), "点击回调 -> " + strFindQualityEngineImpl);
                }
            } else if (strFindQualityEngineImpl == null && "maxq.engine".equals(target3.key)) {
                if (exists(classLoader, target3.known)) {
                    strFindQualityEngineImpl = target3.known;
                    str2 = "已知全名（SDK，稳定）";
                }
                if (strFindQualityEngineImpl != null) {
                    HookKit.log(i2, ClassScannerTag(), "强制画质·引擎层 -> " + strFindQualityEngineImpl);
                }
            } else if (strFindQualityEngineImpl == null && "maxq.impl".equals(target3.key)) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                strFindQualityEngineImpl = findQualityEngineImpl(classLoader, listEnumerateClassNames);
                if (strFindQualityEngineImpl != null) {
                    HookKit.log(i2, ClassScannerTag(), "强制画质·引擎实现(按方法签名) -> " + strFindQualityEngineImpl);
                    str2 = "动态：按方法签名";
                }
            } else if (strFindQualityEngineImpl == null && "maxq.entry".equals(target3.key)) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                String strFindQualityEntry = findQualityEntry(classLoader, listEnumerateClassNames);
                if (strFindQualityEntry != null) {
                    str2 = "动态：结构特征 + 方法名探测";
                }
                if (strFindQualityEntry == null && exists(classLoader, target3.known)) {
                    strFindQualityEntry = target3.known;
                    str2 = "兜底：已知短名";
                }
                if (strFindQualityEntry != null) {
                    String strQualitySetterName = qualitySetterName(HookKit.loadClass(classLoader, strFindQualityEntry), HookKit.loadClass(classLoader, QUALITY_RES_CLS));
                    if (strQualitySetterName != null) {
                        sResolved.put("maxq.entry_method", strQualitySetterName);
                        HookKit.log(i2, ClassScannerTag(), "强制画质·红果入口 -> " + strFindQualityEntry + "." + strQualitySetterName);
                        strFindQualityEngineImpl = strFindQualityEntry;
                    } else {
                        HookKit.log(i2, ClassScannerTag(), "强制画质·入口 " + strFindQualityEntry + " 没找到单参数 Resolution 的 void 方法，放弃");
                        strFindQualityEngineImpl = null;
                        str2 = null;
                    }
                } else {
                    strFindQualityEngineImpl = strFindQualityEntry;
                }
            } else if (strFindQualityEngineImpl == null && "clean.danmaku".equals(target3.key)) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                String strFindDanmakuView = findDanmakuView(classLoader, listEnumerateClassNames);
                if (strFindDanmakuView != null) {
                    str2 = "动态：类名含 danmaku + View 子类";
                }
                if (strFindDanmakuView == null && exists(classLoader, target3.known)) {
                    strFindQualityEngineImpl = target3.known;
                    str2 = "兜底：已知全名";
                } else {
                    strFindQualityEngineImpl = strFindDanmakuView;
                }
                if (strFindQualityEngineImpl != null) {
                    HookKit.log(i2, ClassScannerTag(), "弹幕层 -> " + strFindQualityEngineImpl);
                }
            } else if (strFindQualityEngineImpl == null && target3.shortName) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                String strMatchByTrait3 = matchByTrait(classLoader, target3.key, listEnumerateClassNames);
                if (strMatchByTrait3 != null) {
                    HookKit.log(i2, ClassScannerTag(), target3.key + " 动态特征匹配 -> " + strMatchByTrait3 + "（不再用写死的 " + target3.known + "）");
                    strFindQualityEngineImpl = strMatchByTrait3;
                    str2 = "动态：全表特征匹配";
                }
            } else if (strFindQualityEngineImpl == null) {
                String[] strArrCandidates = target3.candidates();
                int i5 = 0;
                while (i5 < strArrCandidates.length) {
                    String str5 = strArrCandidates[i5];
                    if (str5 != null && !str5.isEmpty() && existsAny(classLoader, str5)) {
                        if (!target3.shortName || i5 != 0 || shortNameSane(classLoader, target3.key, str5)) {
                            String str6 = str3;
                            if (i5 == 0) {
                                str2 = target3.shortName ? str6 : "已知全名";
                            } else {
                                str2 = "备用：其它版本的类名";
                            }
                            strFindQualityEngineImpl = str5;
                            break;
                        }
                        sRejected.add(target3.key);
                        HookKit.log(2, ClassScannerTag(), "短名项 " + target3.key + " 的 " + str5 + " 结构不符（跨版本混淆名漂移），放弃采用");
                    }
                    i5++;
                    strArrCandidates = strArrCandidates;
                    str3 = str3;
                }
            }
            if (strFindQualityEngineImpl == null) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                for (String str7 : target3.candidates()) {
                    if (str7 != null && !str7.isEmpty() && listEnumerateClassNames.contains(str7)) {
                        HookKit.log(2, ClassScannerTag(), target3.key + " 由 dex 名单确认 -> " + str7);
                        str2 = "兜底：dex 里有这个类（加载当时失败）";
                        strFindQualityEngineImpl = str7;
                        break;
                    }
                }
            }
            if (strFindQualityEngineImpl == null && target3.shortName) {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                strFindQualityEngineImpl = matchByTrait(classLoader, target3.key, listEnumerateClassNames);
                if (strFindQualityEngineImpl == null) {
                    str4 = str2;
                }
            } else if (strFindQualityEngineImpl != null) {
                str4 = str2;
            } else {
                if (listEnumerateClassNames == null) {
                    listEnumerateClassNames = enumerateClassNames(classLoader);
                }
                strFindQualityEngineImpl = matchByName(classLoader, target3, listEnumerateClassNames);
                str4 = strFindQualityEngineImpl != null ? "动态：按类名后缀" : str2;
            }
            target3.resolved = strFindQualityEngineImpl;
            if (strFindQualityEngineImpl != null) {
                sResolved.put(target3.key, strFindQualityEngineImpl);
                if (str4 != null) {
                    sHow.put(target3.key, str4);
                }
                if (target3.required) {
                    sSuccessLabels.add(target3.label);
                }
            } else if (target3.required && !target3.spare) {
                sFailedLabels.add(target3.label);
            }
            sDone++;
            i4++;
            z = true;
            i2 = 2;
            str = null;
        }
        writeCache();
        sLoaded = z;
        StringBuilder sb = new StringBuilder();
        int i6 = 0;
        for (Target target4 : TARGETS) {
            if (target4.resolved == null) {
                if (target4.spare) {
                    i6++;
                } else {
                    if (sb.length() > 0) {
                        sb.append(", ");
                    }
                    sb.append(target4.key).append(sRejected.contains(target4.key) ? "(结构不符已否决)" : "(没找到)");
                }
            }
        }
        HookKit.log(2, ClassScannerTag(), "扫描完成 " + sDone + "/" + sTotal + "，定位 " + sResolved.size() + " 项；未定位: " + (sb.length() == 0 ? "无" : sb.toString()) + (i6 > 0 ? "；备用项未命中 " + i6 + " 个（本版本没有，正常）" : Config.SPONSOR_CODE));
        scheduleResultPopup();
    }

    private static String findReparoFacade(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        Class<?> clsLoadClass;
        boolean z;
        String str = sResolved.get("hotfix.base");
        if (str == null || str.isEmpty()) {
            str = "com.bytedance.reparo.IReparoConfig";
        }
        String str2 = null;
        try {
            int i = 0;
            for (String str3 : list) {
                if (str3 != null && str3.indexOf(36) < 0 && (iLastIndexOf = str3.lastIndexOf(46)) > 0 && "com.bytedance.reparo".equals(str3.substring(0, iLastIndexOf))) {
                    int i2 = i + 1;
                    if (i > 200) {
                        break;
                    }
                    if (str3.equals(str) || (clsLoadClass = HookKit.loadClass(classLoader, str3)) == null || clsLoadClass.isInterface()) {
                        i = i2;
                    } else {
                        try {
                            Method[] declaredMethods = clsLoadClass.getDeclaredMethods();
                            int length = declaredMethods.length;
                            int i3 = 0;
                            while (true) {
                                if (i3 >= length) {
                                    z = false;
                                    break;
                                }
                                Class<?>[] parameterTypes = declaredMethods[i3].getParameterTypes();
                                z = true;
                                if (parameterTypes.length == 1 && str.equals(parameterTypes[0].getName())) {
                                    break;
                                }
                                i3++;
                            }
                        } catch (Throwable th) {
                            z = false;
                        }
                        if (!z) {
                            i = i2;
                        } else {
                            if (str2 == null) {
                                str2 = str3;
                            }
                            if (hasSelfStaticField(clsLoadClass)) {
                                str2 = str3;
                                break;
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th2) {
        }
        if (str2 != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "Reparo 门面(动态特征匹配) -> " + str2);
        }
        return str2;
    }

    private static boolean hasSelfStaticField(Class<?> cls) {
        try {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == cls) {
                    return true;
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    static String simpleOf(String str) {
        if (str == null) {
            return Config.SPONSOR_CODE;
        }
        int iLastIndexOf = str.lastIndexOf(46);
        return iLastIndexOf >= 0 ? str.substring(iLastIndexOf + 1) : str;
    }

    private static boolean declaresListField(Class<?> cls) {
        try {
            for (Field field : cls.getDeclaredFields()) {
                String name = field.getType().getName();
                if ("java.util.List".equals(name) || "java.util.ArrayList".equals(name)) {
                    return true;
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static String findPanelSpeedItem(ClassLoader classLoader, List<String> list, boolean z) {
        Class<? super Object> superclass;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) >= 0) {
                    if ((simpleOf(str2.substring(0, str2.lastIndexOf(36))).length() > 3) == z) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null || (superclass = clsLoadClass.getSuperclass()) == null || !simpleOf(superclass.getName()).startsWith("ShortSeriesMorePanelDialogV2$") || !declaresListField(clsLoadClass)) {
                            i = i2;
                        } else {
                            if (z) {
                                str = str2;
                                break;
                            }
                            str = str2;
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "倍速面板档位行(" + (z ? "可读外层" : "混淆外层") + ") -> " + str);
        }
        return str;
    }

    private static String findMoredialogActionList(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(0, iLastIndexOf).endsWith(".moredialog.action")) {
                    int i2 = i + 1;
                    if (i > 400) {
                        break;
                    }
                    Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                    if (clsLoadClass == null || clsLoadClass.isInterface()) {
                        i = i2;
                    } else {
                        try {
                            for (Method method : clsLoadClass.getDeclaredMethods()) {
                                if (Modifier.isStatic(method.getModifiers()) && method.getParameterTypes().length == 0 && method.getReturnType() == List.class) {
                                    str = str2;
                                    break;
                                }
                            }
                        } catch (Throwable th) {
                        }
                        if (str != null) {
                            break;
                        }
                        i = i2;
                    }
                }
            }
        } catch (Throwable th2) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "倍速档位列表构建类 -> " + str);
        }
        return str;
    }

    private static String matchByName(ClassLoader classLoader, Target target, List<String> list) {
        String strSubstring = target.known.substring(target.known.lastIndexOf(46) + 1);
        String strSubstring2 = target.known.contains(".") ? target.known.substring(0, target.known.lastIndexOf(46)) : Config.SPONSOR_CODE;
        for (String str : list) {
            if (str.equals(target.known)) {
                return str;
            }
        }
        for (String str2 : list) {
            if (str2.endsWith("." + strSubstring)) {
                String strSubstring3 = str2.substring(0, (str2.length() - strSubstring.length()) - 1);
                if (!strSubstring2.isEmpty() && strSubstring3.equals(strSubstring2) && exists(classLoader, str2)) {
                    return str2;
                }
            }
        }
        for (String str3 : list) {
            if (str3.endsWith("." + strSubstring)) {
                if (strSubstring2.isEmpty()) {
                    if (exists(classLoader, str3)) {
                        return str3;
                    }
                } else if (str3.contains(strSubstring2.substring(Math.max(0, strSubstring2.lastIndexOf(46) - 0))) && exists(classLoader, str3)) {
                    return str3;
                }
            }
        }
        return null;
    }

    private static String matchByTrait(ClassLoader classLoader, String str, List<String> list) {
        if ("clean.dbltap".equals(str)) {
            return findDoubleTapImpl(classLoader, list);
        }
        if ("ads.onestop.sdk".equals(str)) {
            return findOneStopHostAdapter(classLoader, list);
        }
        if ("ads.privilege".equals(str)) {
            return findNoAdPrivilege(classLoader, list);
        }
        if ("ads.gate".equals(str)) {
            return findAdPositionGate(classLoader, list);
        }
        if ("hotfix.facade".equals(str)) {
            return findReparoFacade(classLoader, list);
        }
        if ("speed.panelitem".equals(str)) {
            return findPanelSpeedItem(classLoader, list, true);
        }
        if ("speed.panelitem2".equals(str)) {
            return findPanelSpeedItem(classLoader, list, false);
        }
        if ("speed.actionc0".equals(str)) {
            return findMoredialogActionList(classLoader, list);
        }
        if ("clean.center".equals(str)) {
            return findCenterView(classLoader, list);
        }
        if ("pendant.dispatch".equals(str)) {
            return findPendantDispatch(classLoader, list);
        }
        if ("pendant.main".equals(str)) {
            return findMainTabBind(classLoader, list);
        }
        if ("adg.tomato".equals(str)) {
            return findAdAvailView(classLoader, list);
        }
        if ("vip.paymgr".equals(str)) {
            return findVipPayMgr(classLoader, list);
        }
        if ("vip.paycmd".equals(str)) {
            return findVipPayCmd(classLoader, list);
        }
        if ("speed.ctrl2".equals(str)) {
            return findSpeedCtrl(classLoader, list);
        }
        if ("speed.util".equals(str)) {
            return findSpeedUtil(classLoader, list);
        }
        boolean zEquals = "set.itembase".equals(str);
        if (!zEquals && !"set.callback".equals(str)) {
            return null;
        }
        int i = 0;
        for (String str2 : list) {
            int iLastIndexOf = str2.lastIndexOf(46);
            if (iLastIndexOf > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                String strSubstring = str2.substring(0, iLastIndexOf);
                if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                    int i2 = i + 1;
                    if (i > 4000) {
                        i = i2;
                        break;
                    }
                    if (zEquals) {
                        if (isItemBase(classLoader, str2)) {
                            return str2;
                        }
                    } else if (isItemCallback(classLoader, str2)) {
                        return str2;
                    }
                    i = i2;
                }
            }
        }
        HookKit.log(2, ClassScannerTag(), "特征匹配(" + str + ") 检查 " + i + " 个候选类，未命中");
        return null;
    }

    private static String findCenterView(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        String str = null;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.widget.FrameLayout");
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass2 == null || clsLoadClass2.isInterface() || (clsLoadClass != null && !clsLoadClass.isAssignableFrom(clsLoadClass2))) {
                            i = i2;
                        } else {
                            try {
                                if (clsLoadClass2.getDeclaredMethod("onDoubleTap", MotionEvent.class).getReturnType() == Boolean.TYPE) {
                                    try {
                                        if (clsLoadClass2.getDeclaredMethod("isAnimating", new Class[0]).getReturnType() == Boolean.TYPE) {
                                            if (str == null || str2.length() < str.length()) {
                                                str = str2;
                                            }
                                            i = i2;
                                        }
                                    } catch (Throwable th) {
                                    }
                                }
                            } catch (Throwable th2) {
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th3) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "双击中央层(clean.center 结构) -> " + str);
        }
        return str;
    }

    private static String findPendantDispatch(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        boolean z;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null || clsLoadClass.isInterface() || !hasSelfStaticField(clsLoadClass)) {
                            i = i2;
                        } else {
                            boolean z2 = true;
                            try {
                                Method[] declaredMethods = clsLoadClass.getDeclaredMethods();
                                int length = declaredMethods.length;
                                int i3 = 0;
                                while (true) {
                                    if (i3 >= length) {
                                        z = false;
                                        break;
                                    }
                                    Method method = declaredMethods[i3];
                                    if (!method.getName().equals("a") || method.getParameterTypes().length != 1 || method.getParameterTypes()[0] != String.class || method.getReturnType() != Boolean.TYPE) {
                                        i3++;
                                    } else {
                                        z = true;
                                        break;
                                    }
                                }
                            } catch (Throwable th) {
                                z = false;
                            }
                            if (z) {
                                try {
                                    Iterator<String> it = viewStringsOf(clsLoadClass).iterator();
                                    do {
                                        if (!it.hasNext()) {
                                            z2 = false;
                                            break;
                                        }
                                    } while (!"global_pendant".equals(it.next()));
                                } catch (Throwable th2) {
                                    z2 = false;
                                }
                                if (z2) {
                                    if (str == null || str2.length() < str.length()) {
                                        str = str2;
                                    }
                                    i = i2;
                                }
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th3) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "福袋分发器(pendant.dispatch 结构) -> " + str);
        }
        return str;
    }

    private static List<String> viewStringsOf(Class<?> cls) {
        ArrayList arrayList = new ArrayList();
        try {
            for (Field field : cls.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object obj = field.get(null);
                    if (obj instanceof CharSequence) {
                        arrayList.add(obj.toString());
                    }
                } catch (Throwable th) {
                }
            }
        } catch (Throwable th2) {
        }
        return arrayList;
    }

    private static String findMainTabBind(ClassLoader classLoader, List<String> list) {
        try {
            if (existsAny(classLoader, "com.dragon.read.pages.main.m")) {
                RemoveFeedVideoAds.coreLog(ClassScannerTag(), "赚钱Tab(com.dragon.read.pages.main) 静态预检命中 -> com.dragon.read.pages.main.m");
                return "com.dragon.read.pages.main.m";
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static String findAdAvailView(ClassLoader classLoader, List<String> list) {
        try {
            int i = 0;
            for (String str : list) {
                if (str != null && str.indexOf(36) < 0) {
                    int i2 = i + 1;
                    if (i <= 2000) {
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
                        if (clsLoadClass != null) {
                            Iterator<Class<?>> it = allInterfaces(clsLoadClass).iterator();
                            while (it.hasNext()) {
                                if (IAD_AVAILABLE_CFG.equals(it.next().getName())) {
                                    RemoveFeedVideoAds.coreLog(ClassScannerTag(), "番茄配置视图(adg.tomato 结构) -> " + str);
                                    return str;
                                }
                            }
                        }
                        i = i2;
                    } else {
                        return null;
                    }
                }
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static String findVipPayMgr(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        boolean z;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null || clsLoadClass.isInterface() || !hasSelfStaticField(clsLoadClass)) {
                            i = i2;
                        } else {
                            boolean z2 = true;
                            try {
                                Method[] declaredMethods = clsLoadClass.getDeclaredMethods();
                                int length = declaredMethods.length;
                                int i3 = 0;
                                while (true) {
                                    if (i3 >= length) {
                                        z = false;
                                        break;
                                    }
                                    Method method = declaredMethods[i3];
                                    if (!method.getName().equals("l") || method.getParameterTypes().length != 1 || method.getParameterTypes()[0] != String.class || method.getReturnType() != Boolean.TYPE) {
                                        i3++;
                                    } else {
                                        z = true;
                                        break;
                                    }
                                }
                            } catch (Throwable th) {
                                z = false;
                            }
                            if (z) {
                                try {
                                    Iterator<String> it = viewStringsOf(clsLoadClass).iterator();
                                    do {
                                        if (!it.hasNext()) {
                                            z2 = false;
                                            break;
                                        }
                                    } while (!"pay_video_statu_2".equals(it.next()));
                                } catch (Throwable th2) {
                                    z2 = false;
                                }
                                if (z2) {
                                    if (str == null || str2.length() < str.length()) {
                                        str = str2;
                                    }
                                    i = i2;
                                }
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th3) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "短剧购买管理器(vip.paymgr 结构) -> " + str);
        }
        return str;
    }

    private static String findVipPayCmd(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        boolean z;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null || clsLoadClass.isInterface() || !hasSelfStaticField(clsLoadClass)) {
                            i = i2;
                        } else {
                            try {
                                Method[] declaredMethods = clsLoadClass.getDeclaredMethods();
                                int length = declaredMethods.length;
                                int i3 = 0;
                                while (true) {
                                    if (i3 >= length) {
                                        z = false;
                                        break;
                                    }
                                    Method method = declaredMethods[i3];
                                    if (method.getName().equals("a") && method.getParameterTypes().length == 2 && method.getParameterTypes()[0] == String.class) {
                                        z = true;
                                        if (method.getParameterTypes()[1] == String.class && method.getReturnType() == Boolean.TYPE) {
                                            break;
                                        }
                                    }
                                    i3++;
                                }
                            } catch (Throwable th) {
                                z = false;
                            }
                            if (!z) {
                                i = i2;
                            } else {
                                if (str == null || str2.length() < str.length()) {
                                    str = str2;
                                }
                                i = i2;
                            }
                        }
                    }
                }
            }
        } catch (Throwable th2) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "短剧付费判定(vip.paycmd 结构) -> " + str);
        }
        return str;
    }

    private static String findSpeedCtrl(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null || !clsLoadClass.isInterface()) {
                            i = i2;
                        } else {
                            try {
                                for (Method method : clsLoadClass.getDeclaredMethods()) {
                                    if (method.getName().equals("m1")) {
                                        Class<?>[] parameterTypes = method.getParameterTypes();
                                        if (parameterTypes.length == 2 && parameterTypes[0] == Float.TYPE && SPEED_CTRL_SIG_PARAM.equals(parameterTypes[1].getName()) && (str == null || str2.length() < str.length())) {
                                            str = str2;
                                        }
                                    }
                                }
                            } catch (Throwable th) {
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th2) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "倍速控制接口(speed.ctrl2 结构) -> " + str);
        }
        return str;
    }

    private static String findSpeedUtil(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null && str2.indexOf(36) < 0 && (iLastIndexOf = str2.lastIndexOf(46)) > 0 && str2.substring(iLastIndexOf + 1).length() <= 3) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                        int i2 = i + 1;
                        if (i > 3000) {
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
                        if (clsLoadClass == null) {
                            i = i2;
                        } else {
                            for (Method method : clsLoadClass.getDeclaredMethods()) {
                                if (method.getName().equals("b") && Modifier.isStatic(method.getModifiers()) && method.getParameterTypes().length == 1 && method.getReturnType() == Float.TYPE) {
                                    str = str2;
                                    break;
                                }
                            }
                            if (str != null) {
                                break;
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
        if (str != null) {
            RemoveFeedVideoAds.coreLog(ClassScannerTag(), "倍速工具类(speed.util 结构) -> " + str);
        }
        return str;
    }

    
    private static String findDoubleTapImpl(ClassLoader classLoader, List<String> list) {
        String str = null;
        try {
            int i = 0;
            for (String str2 : list) {
                if (str2 != null) {
                    int i2 = i + 1;
                    if (i > 6000) {
                        break;
                    }
                    int iLastIndexOf = str2.lastIndexOf(46);
                    if (iLastIndexOf <= 0 || str2.substring(iLastIndexOf + 1).length() > 3) {
                        i = i2;
                    } else {
                        String strSubstring = str2.substring(0, iLastIndexOf);
                        if (strSubstring.length() > 8 || strSubstring.startsWith("android.") || strSubstring.startsWith("androidx.") || strSubstring.startsWith("java.") || strSubstring.startsWith("kotlin.") || !hasOnDoubleTap(classLoader, str2)) {
                            i = i2;
                        } else {
                            if (str == null || str2.length() < str.length()) {
                                str = str2;
                            }
                            i = i2;
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
        if (str != null) {
            HookKit.log(2, ClassScannerTag(), "双击实现(动态) -> " + str);
        }
        return str;
    }

    private static boolean isHostAdapter(ClassLoader classLoader, String str) {
        try {
            for (Method method : Class.forName(str, false, classLoader).getDeclaredMethods()) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (method.getName().equals("y") && parameterTypes.length == 1 && SERIES_AD_SCENE.equals(parameterTypes[0].getName()) && method.getReturnType() == String.class) {
                    return true;
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static String findOneStopHostAdapter(ClassLoader classLoader, List<String> list) {
        for (String str : list) {
            if (str != null && str.indexOf(36) < 0 && str.startsWith("com.dragon.read.ad.onestop.seriessdk.adapter.") && isHostAdapter(classLoader, str)) {
                HookKit.log(2, ClassScannerTag(), "一站式宿主(动态) -> " + str);
                return str;
            }
        }
        return null;
    }

    private static String findAdPositionGate(ClassLoader classLoader, List<String> list) {
        int iLastIndexOf;
        if (list == null || list.isEmpty()) {
            return null;
        }
        int i = 0;
        for (String str : list) {
            if (str != null && str.indexOf(36) < 0 && (iLastIndexOf = str.lastIndexOf(46)) > 0 && str.substring(iLastIndexOf + 1).length() <= 3) {
                String strSubstring = str.substring(0, iLastIndexOf);
                if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.")) {
                    int i2 = i + 1;
                    if (i > 4000) {
                        i = i2;
                        break;
                    }
                    Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
                    if (clsLoadClass != null && !clsLoadClass.isInterface()) {
                        try {
                            if (clsLoadClass.getDeclaredMethod("b", String.class).getReturnType() == Boolean.TYPE && clsLoadClass.getDeclaredMethod("d", String.class).getReturnType() == Boolean.TYPE) {
                                HookKit.log(2, ClassScannerTag(), "广告位置闸(ads.gate) 结构特征命中 -> " + str + "（检查 " + i2 + " 个候选）");
                                return str;
                            }
                        } catch (Throwable th) {
                        }
                    }
                    i = i2;
                }
            }
        }
        HookKit.log(2, ClassScannerTag(), "广告位置闸(ads.gate) 特征匹配：" + i + " 个候选，未命中");
        return null;
    }

    private static boolean isNoAdPrivilege(ClassLoader classLoader, String str) {
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            if (cls.isInterface()) {
                return false;
            }
            boolean z = false;
            boolean z2 = false;
            for (Method method : cls.getDeclaredMethods()) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (method.getName().equals("i") && parameterTypes.length == 1 && parameterTypes[0] == String.class && method.getReturnType() == Boolean.TYPE) {
                    z = true;
                } else if (method.getName().equals("m") && parameterTypes.length == 0 && method.getReturnType() == Boolean.TYPE) {
                    z2 = true;
                }
            }
            return z && z2;
        } catch (Throwable th) {
            return false;
        }
    }

    private static String findNoAdPrivilege(ClassLoader classLoader, List<String> list) {
        for (String str : list) {
            if (str != null && str.indexOf(36) < 0 && str.startsWith("com.dragon.read.ad.shortseries.privilege.") && isNoAdPrivilege(classLoader, str)) {
                HookKit.log(2, ClassScannerTag(), "短剧免广权益(动态) -> " + str);
                return str;
            }
        }
        return null;
    }

    private static boolean hasOnDoubleTap(ClassLoader classLoader, String str) {
        boolean z;
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            if (cls.isInterface()) {
                return false;
            }
            Method[] declaredMethods = cls.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    z = false;
                    break;
                }
                if ("onDoubleTap".equals(declaredMethods[i].getName())) {
                    z = true;
                    break;
                }
                i++;
            }
            if (!z) {
                return false;
            }
            for (Class<?> cls2 : cls.getInterfaces()) {
                if (cls2.getName().indexOf("GestureDetector") >= 0) {
                    return true;
                }
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isItemBase(ClassLoader classLoader, String str) {
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            if (cls.isInterface()) {
                return false;
            }
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = false;
            for (Field field : cls.getDeclaredFields()) {
                String name = field.getName();
                if (name.equals("e") && field.getType() == CharSequence.class) {
                    z = true;
                } else if (name.equals("n")) {
                    z2 = true;
                } else if (name.equals("o") && field.getType() == AtomicBoolean.class) {
                    z3 = true;
                } else if (name.equals("p") && field.getType().getName().contains("OnCheckedChangeListener")) {
                    z4 = true;
                }
            }
            return z && z2 && z3 && z4;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isItemCallback(ClassLoader classLoader, String str) {
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            if (!cls.isInterface()) {
                return false;
            }
            for (Method method : cls.getDeclaredMethods()) {
                if (method.getName().equals("b")) {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 3 && parameterTypes[0] == View.class) {
                        return true;
                    }
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static boolean shortNameSane(ClassLoader classLoader, String str, String str2) {
        try {
            if ("clean.center".equals(str)) {
                return Class.forName("android.view.View", false, classLoader).isAssignableFrom(Class.forName(str2, false, classLoader));
            }
            if ("clean.dbltap".equals(str)) {
                Method[] declaredMethods = Class.forName(str2, false, classLoader).getDeclaredMethods();
                for (Method method : declaredMethods) {
                    if ("onDoubleTap".equals(method.getName())) {
                        return true;
                    }
                }
                return false;
            }
            if ("ads.onestop.sdk".equals(str)) {
                return isHostAdapter(classLoader, str2);
            }
            if ("ads.privilege".equals(str)) {
                return isNoAdPrivilege(classLoader, str2);
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isExcludedSettings(String str) {
        for (String str2 : SETTINGS_EXCLUDE) {
            if (str.contains(str2)) {
                return true;
            }
        }
        return false;
    }

    private static String findListBuilderMethod(ClassLoader classLoader, String str) {
        try {
            Class<?> cls = Class.forName(str, false, classLoader);
            if (cls == null) {
                return null;
            }
            for (Method method : cls.getDeclaredMethods()) {
                String name = method.getName();
                int i = ("s1".equals(name) || "t1".equals(name)) ? 0 : i + 1;
                return name;
            }
            for (Method method2 : cls.getDeclaredMethods()) {
                Class<?>[] parameterTypes = method2.getParameterTypes();
                if (parameterTypes.length == 1 && List.class.isAssignableFrom(method2.getReturnType()) && isAdapterType(parameterTypes[0])) {
                    return method2.getName();
                }
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static String itemBaseFromSignature(ClassLoader classLoader, String str, String str2) {
        if (str == null || str2 == null) {
            return null;
        }
        try {
            for (Method method : Class.forName(str, false, classLoader).getDeclaredMethods()) {
                if (method.getName().equals(str2)) {
                    Type genericReturnType = method.getGenericReturnType();
                    if (genericReturnType instanceof ParameterizedType) {
                        Type[] actualTypeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
                        if (actualTypeArguments.length == 1) {
                            Type type = actualTypeArguments[0];
                            if (type instanceof Class) {
                                return ((Class) type).getName();
                            }
                        } else {
                            continue;
                        }
                    } else {
                        continue;
                    }
                }
            }
        } catch (Throwable th) {
            HookKit.log(2, ClassScannerTag(), "签名提取基类失败 " + th);
        }
        return null;
    }

    private static String findQualityEntry(ClassLoader classLoader, List<String> list) {
        boolean z;
        try {
            Class<?> cls = Class.forName(QUALITY_RES_CLS, false, classLoader);
            if (cls == null) {
                return null;
            }
            int i = 0;
            for (String str : list) {
                int iLastIndexOf = str.lastIndexOf(46);
                if (iLastIndexOf > 0 && str.substring(iLastIndexOf + 1).length() <= 2 && iLastIndexOf <= 4) {
                    int i2 = i + 1;
                    if (i > 4000) {
                        i = i2;
                        break;
                    }
                    try {
                        Class<?> cls2 = Class.forName(str, false, classLoader);
                        if (!cls2.isInterface() && !cls2.isEnum() && !cls2.isAnnotation()) {
                            Field[] declaredFields = cls2.getDeclaredFields();
                            int length = declaredFields.length;
                            int i3 = 0;
                            while (true) {
                                if (i3 >= length) {
                                    z = false;
                                    break;
                                }
                                if (declaredFields[i3].getType() == cls) {
                                    z = true;
                                    break;
                                }
                                i3++;
                            }
                            if (z && qualitySetterName(cls2, cls) != null) {
                                return str;
                            }
                        }
                    } catch (Throwable th) {
                    }
                    i = i2;
                }
            }
            HookKit.log(2, ClassScannerTag(), "强制画质·入口: 检查 " + i + " 个短混淆类，没有命中（将只拦截引擎层）");
        } catch (Throwable th2) {
            HookKit.log(2, ClassScannerTag(), "强制画质·入口查找失败 " + th2);
        }
        return null;
    }

    private static String findQualityEngineImpl(ClassLoader classLoader, List<String> list) {
        try {
            Class<?> cls = Class.forName(QUALITY_RES_CLS, false, classLoader);
            if (cls == null) {
                return null;
            }
            for (String str : list) {
                if (str != null && str.indexOf(36) < 0 && str.startsWith("com.ss.ttvideoengine.")) {
                    Class<?> cls2 = Class.forName(str, false, classLoader);
                    if (cls2 != null && !cls2.isInterface() && !cls2.isEnum()) {
                        cls2.getMethod("getCurrentResolution", new Class[0]);
                        cls2.getMethod("configResolution", cls);
                        return str;
                    }
                }
            }
            HookKit.log(2, ClassScannerTag(), "强制画质·引擎实现: 没找到同时有 getCurrentResolution/configResolution 的类");
        } catch (Throwable th) {
            HookKit.log(2, ClassScannerTag(), "强制画质·引擎实现查找失败 " + th);
        }
        return null;
    }

    private static String qualitySetterName(Class<?> cls, Class<?> cls2) {
        if (cls == null || cls2 == null) {
            return null;
        }
        try {
            for (Method method : cls.getDeclaredMethods()) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 1 && parameterTypes[0] == cls2 && method.getReturnType() == Void.TYPE) {
                    return method.getName();
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private static String findDanmakuView(ClassLoader classLoader, List<String> list) {
        Class<?> cls;
        int i = 0;
        try {
            cls = Class.forName("android.view.View", false, classLoader);
        } catch (Throwable th) {
            cls = null;
        }
        try {
            if (exists(classLoader, DANMAKU_KNOWN) && (cls == null || isViewSubclass(cls, classLoader, DANMAKU_KNOWN))) {
                HookKit.log(2, ClassScannerTag(), "弹幕层: 命中已知全名 com.ixigua.common.meteor.view.DanmakuView");
                return DANMAKU_KNOWN;
            }
            for (String str : list) {
                if (str != null) {
                    if (str.indexOf(36) >= 0) {
                        continue;
                    } else if (str.endsWith("DanmakuView")) {
                        if (cls != null && !isViewSubclass(cls, classLoader, str)) {
                        }
                        return str;
                    }
                }
            }
            for (String str2 : list) {
                if (str2 != null) {
                    if (str2.indexOf(36) < 0) {
                        if (str2.toLowerCase().contains("danmaku")) {
                            if (cls != null && !isViewSubclass(cls, classLoader, str2)) {
                            }
                            return str2;
                        }
                    }
                }
            }
            for (String str3 : list) {
                if (str3 != null && str3.indexOf(36) < 0 && str3.endsWith("DanmakuView")) {
                    HookKit.log(2, ClassScannerTag(), "弹幕层: 按类名兜底命中 " + str3 + "（未校验 View）");
                    return str3;
                }
            }
            StringBuilder sb = new StringBuilder();
            for (String str4 : list) {
                if (str4 != null && str4.indexOf(36) < 0 && str4.toLowerCase().contains("danmaku")) {
                    int i2 = i + 1;
                    if (i < 12) {
                        sb.append(str4).append(' ');
                    }
                    i = i2;
                }
            }
            HookKit.log(2, ClassScannerTag(), "弹幕层: 未命中，含 danmaku 的顶层类共 " + i + " 个: " + ((Object) sb));
            return null;
        } catch (Throwable th2) {
            HookKit.log(2, ClassScannerTag(), "弹幕层查找失败 " + th2);
        }
    }

    private static boolean isViewSubclass(Class<?> cls, ClassLoader classLoader, String str) {
        try {
            return cls.isAssignableFrom(Class.forName(str, false, classLoader));
        } catch (Throwable th) {
            return false;
        }
    }

    private static String callbackFromItemBase(ClassLoader classLoader, String str) {
        Class<?> type;
        if (str == null) {
            return null;
        }
        try {
            for (Field field : Class.forName(str, false, classLoader).getDeclaredFields()) {
                if ("n".equals(field.getName()) && (type = field.getType()) != null && type.isInterface()) {
                    return type.getName();
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private static boolean isAdapterType(Class<?> cls) {
        if (cls == null) {
            return false;
        }
        Class<?> superclass = cls;
        int i = 0;
        while (superclass != null) {
            int i2 = i + 1;
            if (i >= 12) {
                break;
            }
            try {
                String name = superclass.getName();
                if (!name.contains("RecyclerView$Adapter") && !name.contains("recyclerview.widget.RecyclerView")) {
                    superclass = superclass.getSuperclass();
                    i = i2;
                }
                return true;
            } catch (Throwable th) {
            }
            return false;
        }
        Iterator<Class<?>> it = allInterfaces(cls).iterator();
        while (it.hasNext()) {
            if (it.next().getName().contains("RecyclerView")) {
                return true;
            }
        }
        String lowerCase = cls.getName().toLowerCase();
        if (!lowerCase.contains("recyler") && !lowerCase.contains("recycler")) {
            return false;
        }
        return true;
    }

    private static List<Class<?>> allInterfaces(Class<?> cls) {
        ArrayList arrayList = new ArrayList();
        try {
            ArrayDeque arrayDeque = new ArrayDeque();
            arrayDeque.add(cls);
            int i = 0;
            while (!arrayDeque.isEmpty()) {
                int i2 = i + 1;
                if (i >= 60) {
                    break;
                }
                Class cls2 = (Class) arrayDeque.poll();
                if (cls2 != null) {
                    for (Class<?> cls3 : cls2.getInterfaces()) {
                        if (cls3 != null && !arrayList.contains(cls3)) {
                            arrayList.add(cls3);
                            arrayDeque.add(cls3);
                        }
                    }
                    if (cls2.getSuperclass() != null) {
                        arrayDeque.add(cls2.getSuperclass());
                    }
                }
                i = i2;
            }
        } catch (Throwable th) {
        }
        return arrayList;
    }

    private static String findSettingsActivity(ClassLoader classLoader) {
        for (String str : SETTINGS_CANDIDATES) {
            if (exists(classLoader, str)) {
                return str;
            }
        }
        for (String str2 : enumerateClassNames(classLoader)) {
            if (str2.endsWith("SettingsActivity") && str2.toLowerCase().contains("settings") && !isExcludedSettings(str2) && exists(classLoader, str2)) {
                return str2;
            }
        }
        return null;
    }

    public static boolean entryUsable(ClassLoader classLoader) {
        String str = get("set.activity");
        return (str == null || findListBuilderMethod(classLoader, str) == null) ? false : true;
    }

    public static String entryMethod() {
        String str = get("set.entry_method");
        return (str == null || str.isEmpty()) ? "s1" : str;
    }

    public static void writeHeartbeat() {
        try {
            long jProcStartMs = procStartMs(Process.myPid());
            String str = "start=" + jProcStartMs + "\nver=4.9\nverCode=" + Config.VERSION_CODE + "\nt=" + System.currentTimeMillis() + "\n";
            File file = new File(HEARTBEAT_PATH);
            File parentFile = file.getParentFile();
            if (parentFile == null || parentFile.exists() || parentFile.mkdirs()) {
                FileOutputStream fileOutputStream = new FileOutputStream(file, false);
                fileOutputStream.write(str.getBytes("UTF-8"));
                fileOutputStream.flush();
                fileOutputStream.close();
                HookKit.log(2, ClassScannerTag(), "心跳已写入 start=" + jProcStartMs);
            }
        } catch (Throwable th) {
            HookKit.log(2, ClassScannerTag(), "写心跳失败 " + th);
        }
    }

    public static long procStartMs(int i) {
        if (i <= 0) {
            return -1L;
        }
        BufferedReader bufferedReader = null;
        try {
            BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/" + i + "/stat")));
            try {
                String line = bufferedReader2.readLine();
                if (line == null) {
                    try {
                        bufferedReader2.close();
                    } catch (Throwable th) {
                    }
                    return -1L;
                }
                int iLastIndexOf = line.lastIndexOf(41);
                if (iLastIndexOf < 0) {
                    try {
                        bufferedReader2.close();
                    } catch (Throwable th2) {
                    }
                    return -1L;
                }
                String[] strArrSplit = line.substring(iLastIndexOf + 2).split(" ");
                if (strArrSplit.length < 20) {
                    try {
                        bufferedReader2.close();
                    } catch (Throwable th3) {
                    }
                    return -1L;
                }
                long jCurrentTimeMillis = (System.currentTimeMillis() - SystemClock.elapsedRealtime()) + (Long.parseLong(strArrSplit[19]) * 10);
                try {
                    bufferedReader2.close();
                } catch (Throwable th4) {
                }
                return jCurrentTimeMillis;
            } catch (Throwable th5) {
                bufferedReader = bufferedReader2;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable th6) {
                    }
                }
                return -1L;
            }
        } catch (Throwable th7) {
        }
    }

    public static String[] cachePaths() {
        return (String[]) CACHE_PATHS.clone();
    }

    public static String cacheSummaryShort() {
        try {
            loadCache();
            int i = 0;
            int i2 = 0;
            int i3 = 0;
            int i4 = 0;
            for (Target target : TARGETS) {
                if (!target.spare || sResolved.get(target.key) != null) {
                    i2++;
                    if (sResolved.get(target.key) != null) {
                        i++;
                        if (howIsDynamic(howOf(target.key))) {
                            i4++;
                        }
                    } else if (!target.spare) {
                        i3++;
                    }
                }
            }
            return "适配时宿主: 红果 " + ((sCachedHostVersion == null || sCachedHostVersion.isEmpty()) ? "（未记录）" : sCachedHostVersion) + "\n特征项 " + i + " / " + i2 + " 已适配" + (i4 > 0 ? "（其中动态 " + i4 + " 项）" : Config.SPONSOR_CODE) + "\n" + (i3 == 0 ? "状态：全部正常 ✓" : "状态：未适配 " + i3 + " 项（多数功能有运行时兜底）") + "\n不需要适配的功能：" + RUNTIME_FEATURES.length + " 组";
        } catch (Throwable th) {
            return "读取缓存失败: " + th;
        }
    }

    public static void markEntryMissing() {
        sEntryMissing = true;
    }

    public static void maybeShowEntryHint(final Activity activity) {
        if (!sEntryMissing || sEntryHintShown || sAwaitDisclaimer || activity == null || activity.isFinishing() || activity.getWindow() == null) {
            return;
        }
        sEntryHintShown = true;
        H.post(new Runnable() { // from class: com.hgdj.mod.ClassScanner.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    LinearLayout linearLayout = new LinearLayout(activity);
                    linearLayout.setOrientation(1);
                    linearLayout.setPadding(Ui.dp(activity, 24.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 24.0f), Ui.dp(activity, 8.0f));
                    LinearLayout linearLayout2 = new LinearLayout(activity);
                    linearLayout2.setOrientation(0);
                    linearLayout2.setGravity(16);
                    TextView textView = new TextView(activity);
                    textView.setText("!");
                    textView.setTextSize(20.0f);
                    textView.setTypeface(Typeface.DEFAULT_BOLD);
                    textView.setTextColor(-1);
                    textView.setGravity(17);
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setShape(1);
                    gradientDrawable.setColor(-50384);
                    textView.setBackground(gradientDrawable);
                    int iDp = Ui.dp(activity, 32.0f);
                    textView.setLayoutParams(new LinearLayout.LayoutParams(iDp, iDp));
                    linearLayout2.addView(textView);
                    TextView textViewText = Ui.text(activity, "设置入口未适配", 19.0f, -50384);
                    textViewText.setTypeface(Typeface.DEFAULT_BOLD);
                    textViewText.setPadding(Ui.dp(activity, 10.0f), 0, 0, 0);
                    linearLayout2.addView(textViewText);
                    linearLayout.addView(linearLayout2);
                    linearLayout.addView(Ui.divider(activity));
                    TextView textViewText2 = Ui.text(activity, "当前红果版本的“设置”页结构与模块不匹配，「白果助手」入口暂时无法显示。\n\n其余功能仍可正常使用；如需设置入口，请更新到【最新版红果】后重启应用重新适配。", 13.0f, -15658732);
                    textViewText2.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
                    linearLayout.addView(textViewText2);
                    new AlertDialog.Builder(activity).setView(linearLayout).setPositiveButton("知道了", (DialogInterface.OnClickListener) null).show();
                } catch (Throwable th) {
                    HookKit.log(2, ClassScanner.ClassScannerTag(), "入口提示弹窗失败 " + th);
                }
            }
        });
    }

    private static boolean exists(ClassLoader classLoader, String str) {
        if (str == null) {
            return false;
        }
        try {
            Class.forName(str, false, classLoader);
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean existsAny(ClassLoader classLoader, String str) {
        ClassLoader classLoader2;
        if (str == null) {
            return false;
        }
        if (exists(classLoader, str)) {
            return true;
        }
        try {
            Object objInvoke = Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
            if ((objInvoke instanceof Context) && (classLoader2 = ((Context) objInvoke).getClassLoader()) != null && classLoader2 != classLoader && exists(classLoader2, str)) {
                return true;
            }
        } catch (Throwable th) {
        }
        try {
            Class.forName(str, false, ClassScanner.class.getClassLoader());
            return true;
        } catch (Throwable th2) {
            try {
                Class.forName(str);
                return true;
            } catch (Throwable th3) {
                return false;
            }
        }
    }

    public static List<String> classNames(ClassLoader classLoader) {
        List<String> list = sAllNames;
        if (list != null && !list.isEmpty()) {
            return list;
        }
        synchronized (ClassScanner.class) {
            List<String> list2 = sAllNames;
            if (list2 != null && !list2.isEmpty()) {
                return list2;
            }
            List<String> listEnumerateClassNames = enumerateClassNames(classLoader);
            if (listEnumerateClassNames != null && !listEnumerateClassNames.isEmpty()) {
                sAllNames = listEnumerateClassNames;
            }
            if (listEnumerateClassNames == null) {
                listEnumerateClassNames = new ArrayList<>();
            }
            return listEnumerateClassNames;
        }
    }

    private static List<String> enumerateClassNames(ClassLoader classLoader) {
        ArrayList arrayList = new ArrayList();
        String[] strArr = {"pathList", "dexPathList", "mDexPathList"};
        for (int i = 0; i < 3; i++) {
            try {
                Object fieldDeep = getFieldDeep(classLoader, strArr[i]);
                if (fieldDeep != null) {
                    String[] strArr2 = {"dexElements", "mDexElements"};
                    for (int i2 = 0; i2 < 2; i2++) {
                        Object fieldDeep2 = getFieldDeep(fieldDeep, strArr2[i2]);
                        if (fieldDeep2 instanceof Object[]) {
                            for (Object obj : (Object[]) fieldDeep2) {
                                if (obj != null) {
                                    Object fieldDeep3 = getFieldDeep(obj, "dexFile");
                                    if (fieldDeep3 == null) {
                                        fieldDeep3 = getFieldDeep(obj, "mDexFile");
                                    }
                                    if (fieldDeep3 != null) {
                                        try {
                                            Object objInvoke = fieldDeep3.getClass().getMethod("entries", new Class[0]).invoke(fieldDeep3, new Object[0]);
                                            if (objInvoke instanceof Enumeration) {
                                                Enumeration enumeration = (Enumeration) objInvoke;
                                                while (enumeration.hasMoreElements()) {
                                                    Object objNextElement = enumeration.nextElement();
                                                    if (objNextElement instanceof String) {
                                                        arrayList.add((String) objNextElement);
                                                    }
                                                }
                                            }
                                        } catch (Throwable th) {
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!arrayList.isEmpty()) {
                        return arrayList;
                    }
                }
            } catch (Throwable th2) {
            }
        }
        return arrayList;
    }

    private static Object getFieldDeep(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        Class<?> superclass = obj.getClass();
        int i = 0;
        while (superclass != null) {
            int i2 = i + 1;
            if (i >= 8) {
                break;
            }
            try {
                Field declaredField = superclass.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField.get(obj);
            } catch (Throwable th) {
                superclass = superclass.getSuperclass();
                i = i2;
            }
        }
        return null;
    }

    private static File cacheFile() {
        try {
            return new File(CACHE_PATHS[0]);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void loadCacheFromAll() {
        for (String str : CACHE_PATHS) {
            File file = new File(str);
            if (file.exists() && file.canRead()) {
                Map<String, String> cacheFile = readCacheFile(file);
                if (cacheFile.isEmpty()) {
                    continue;
                } else {
                    for (Map.Entry<String, String> entry : cacheFile.entrySet()) {
                        String key = entry.getKey();
                        String value = entry.getValue();
                        if ("host_version".equals(key)) {
                            if (sCachedHostVersion == null) {
                                sCachedHostVersion = value;
                            }
                        } else if (!value.isEmpty()) {
                            if (key.startsWith("how.")) {
                                sHow.put(key.substring(4), value);
                            } else if ("-".equals(value)) {
                                sRejected.add(key);
                            } else {
                                Map<String, String> map = sResolved;
                                if (!map.containsKey(key)) {
                                    map.put(key, value);
                                    for (Target target : TARGETS) {
                                        if (target.key.equals(key)) {
                                            target.resolved = value;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!sResolved.isEmpty()) {
                        return;
                    }
                }
            }
        }
    }

    private static Map<String, String> readCacheFile(File file) {
        int iIndexOf;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        BufferedReader bufferedReader = null;
        try {
            try {
                BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                while (true) {
                    try {
                        String line = bufferedReader2.readLine();
                        if (line == null) {
                            break;
                        }
                        String strTrim = line.trim();
                        if (!strTrim.isEmpty() && !strTrim.startsWith("#") && (iIndexOf = strTrim.indexOf(61)) > 0) {
                            linkedHashMap.put(strTrim.substring(0, iIndexOf).trim(), strTrim.substring(iIndexOf + 1).trim());
                        }
                    } catch (Throwable th) {
                        bufferedReader = bufferedReader2;
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }
                        return linkedHashMap;
                    }
                }
                bufferedReader2.close();
            } catch (Throwable th2) {
            }
        } catch (Throwable th3) {
        }
        return linkedHashMap;
    }

    private static void loadCache() {
        sLoaded = true;
        loadCacheFromAll();
        invalidateHasCache();
    }

    private static void writeCache() {
        for (String str : CACHE_PATHS) {
            writeCacheFile(new File(str));
        }
        sHasCache = 1;
    }

    private static void writeCacheFile(File file) {
        FileOutputStream fileOutputStream;
        OutputStreamWriter outputStreamWriter = null;
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null && ((!parentFile.exists() && !parentFile.mkdirs()) || !parentFile.canWrite())) {
                return;
            }
            File file2 = new File(parentFile, file.getName() + ".tmp");
            fileOutputStream = new FileOutputStream(file2, false);
            try {
                OutputStreamWriter outputStreamWriter2 = new OutputStreamWriter(fileOutputStream, "UTF-8");
                try {
                    outputStreamWriter2.write("# 白果助手 特征扫描缓存（ClassScanner）\n");
                    outputStreamWriter2.write("# 每行 key=类全名，删除本文件会触发重新扫描\n");
                    if (sCurrentHostVersion != null && !sCurrentHostVersion.isEmpty()) {
                        outputStreamWriter2.write("host_version=" + sCurrentHostVersion + "\n");
                    }
                    for (Map.Entry<String, String> entry : sResolved.entrySet()) {
                        if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                            outputStreamWriter2.write(entry.getKey() + "=" + entry.getValue() + "\n");
                        }
                    }
                    for (Map.Entry<String, String> entry2 : sHow.entrySet()) {
                        if (entry2.getValue() != null && !entry2.getValue().isEmpty()) {
                            outputStreamWriter2.write("how." + entry2.getKey() + "=" + entry2.getValue() + "\n");
                        }
                    }
                    Iterator<String> it = sRejected.iterator();
                    while (it.hasNext()) {
                        outputStreamWriter2.write(it.next() + "=-\n");
                    }
                    outputStreamWriter2.flush();
                    outputStreamWriter2.close();
                    fileOutputStream.close();
                    if (file.exists()) {
                        file.delete();
                    }
                    file2.renameTo(file);
                    return;
                } catch (Throwable th) {
                    outputStreamWriter = outputStreamWriter2;
                }
            } catch (Throwable th2) {
            }
        } catch (Throwable th3) {
            fileOutputStream = null;
        }
        if (outputStreamWriter != null) {
            try {
                outputStreamWriter.close();
            } catch (Throwable th4) {
            }
        }
        if (fileOutputStream != null) {
            try {
                fileOutputStream.close();
            } catch (Throwable th5) {
            }
        }
    }

    public static void clearCacheOnly() {
        clearCache();
        HookKit.log(2, ClassScannerTag(), "适配缓存已清除，下次启动将重新扫描");
    }

    public static void showUiIfNeeded(final Activity activity) {
        if (activity == null || sAwaitDisclaimer) {
            return;
        }
        boolean zHasCache = hasCache();
        if (!zHasCache && !sScanning && !sScanRequested) {
            try {
                prepare(activity.getClass().getClassLoader(), activity);
            } catch (Throwable th) {
                HookKit.log(2, ClassScannerTag(), "showUiIfNeeded 触发扫描失败 " + th);
            }
        }
        if (sShownSuccess) {
            return;
        }
        if (sUiShown && zHasCache) {
            return;
        }
        if (sScanRequested || sScanning) {
            sUiShown = true;
            HookKit.log(2, ClassScannerTag(), "showUiIfNeeded 弹窗: act=" + activity.getClass().getName() + " hasCache=" + zHasCache + " sScanning=" + sScanning + " sScanRequested=" + sScanRequested);
            H.post(new Runnable() { // from class: com.hgdj.mod.ClassScanner.4
                @Override // java.lang.Runnable
                public void run() {
                    boolean zShowResult;
                    if (ClassScanner.sScanning) {
                        ClassScanner.showProgress(activity);
                        zShowResult = true;
                    } else {
                        zShowResult = ClassScanner.showResult(activity);
                    }
                    if (zShowResult) {
                        boolean unused = ClassScanner.sShownSuccess = true;
                    }
                }
            });
        }
    }

    private static boolean canShowDisclaimerOn(Activity activity) {
        if (activity != null) {
            try {
                String name = activity.getClass().getName();
                if (name.equals(DISCLAIMER_PAGE_SUFFIX) || name.endsWith(".MainFragmentActivity")) {
                    return true;
                }
            } catch (Throwable th) {
            }
        }
        return sDisclaimerFirstSeen > 0 && System.currentTimeMillis() - sDisclaimerFirstSeen > DISCLAIMER_WAIT_MS;
    }

    public static void scheduleDisclaimer(final Activity activity) {
        if (!sAwaitDisclaimer || sDisclaimerScheduled || sDisclaimerShown) {
            return;
        }
        if (sDisclaimerFirstSeen == 0) {
            sDisclaimerFirstSeen = System.currentTimeMillis();
        }
        if (!canShowDisclaimerOn(activity)) {
            if (!sDisclaimerWaitLogged) {
                sDisclaimerWaitLogged = true;
                HookKit.log(2, ClassScannerTag(), "协议等主界面再弹（当前=" + (activity == null ? Config.SPONSOR_CODE : activity.getClass().getName()) + "）");
                return;
            }
            return;
        }
        sDisclaimerScheduled = true;
        HookKit.log(2, ClassScannerTag(), "已安排使用协议弹窗（2 秒后），act=" + activity.getClass().getName());
        H.postDelayed(new Runnable() { // from class: com.hgdj.mod.ClassScanner.5
            @Override // java.lang.Runnable
            public void run() {
                Activity activity2 = activity;
                try {
                    Activity activity3 = ClassScanner.topActivity();
                    if (activity3 != null && !activity3.isFinishing()) {
                        activity2 = activity3;
                    }
                } catch (Throwable th) {
                }
                HookKit.log(2, ClassScanner.ClassScannerTag(), "尝试弹出使用协议，act=" + (activity2 == null ? Config.SPONSOR_CODE : activity2.getClass().getName()));
                ClassScanner.maybeShowDisclaimer(activity2);
            }
        }, 2000L);
    }

    public static void maybeShowDisclaimer(final Activity activity) {
        HookKit.log(2, ClassScannerTag(), "maybeShowDisclaimer: act=" + (activity == null ? Config.SPONSOR_CODE : activity.getClass().getName()) + " await=" + sAwaitDisclaimer + " shown=" + sDisclaimerShown);
        if (activity == null || !sAwaitDisclaimer || sDisclaimerShown) {
            return;
        }
        if (!canShowDisclaimerOn(activity)) {
            HookKit.log(2, ClassScannerTag(), "使用协议: 当前不是主界面（" + activity.getClass().getName() + "），等主界面再弹");
            sDisclaimerScheduled = false;
        } else if (activity.isFinishing() || activity.getWindow() == null) {
            HookKit.log(2, ClassScannerTag(), "使用协议: Activity 不可用，稍后重试");
            sDisclaimerShown = false;
            sDisclaimerScheduled = false;
        } else {
            sDisclaimerShown = true;
            H.post(new Runnable() { // from class: com.hgdj.mod.ClassScanner.6
                @Override // java.lang.Runnable
                public void run() {
                    ClassScanner.showDisclaimer(activity);
                }
            });
        }
    }

    
    public static void showDisclaimer(final Activity activity) {
        if (activity != null) {
            try {
                if (!activity.isFinishing() && activity.getWindow() != null) {
                    LinearLayout linearLayout = new LinearLayout(activity);
                    linearLayout.setOrientation(1);
                    linearLayout.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 8.0f));
                    linearLayout.addView(Ui.macHeaderMac(activity, "使用协议"));
                    TextView textViewText = Ui.text(activity, "使用前请阅读并同意以下条款", 12.5f, -7434605);
                    textViewText.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 10.0f));
                    linearLayout.addView(textViewText);
                    LinearLayout linearLayoutMacCard = Ui.macCard(activity);
                    TextView textViewText2 = Ui.text(activity, "本模块仅供学习交流与个人技术研究使用。\n\n1. 请务必在获取后 24 小时内完成学习，并自行删除本模块；\n2. 严禁用于任何商业用途、盈利场景或非法用途；\n3. 请尊重目标应用的版权与权益，禁止传播、二次分发或售卖；\n4. 使用本模块产生的任何后果，由使用者自行承担；\n5. 请在体验后 24 小时内卸载，并支持正版内容。", 13.0f, -15658732);
                    textViewText2.setLineSpacing(Ui.dp(activity, 4.0f), 1.0f);
                    linearLayoutMacCard.addView(textViewText2);
                    linearLayoutMacCard.addView(Ui.divider(activity));
                    TextView textViewText3 = Ui.text(activity, "6. 版本不匹配时请更新到【最新版红果】后重启，功能异常与作者无关。", 13.0f, -50384);
                    textViewText3.setTypeface(Typeface.DEFAULT_BOLD);
                    linearLayoutMacCard.addView(textViewText3);
                    linearLayoutMacCard.addView(Ui.divider(activity));
                    TextView textViewText4 = Ui.text(activity, "⚠️ 注意与声明\n本项目仅供学习以及技术交流，开发者不对此模块造成的任何后果承担责任。", 13.0f, -50384);
                    textViewText4.setTypeface(Typeface.DEFAULT_BOLD);
                    textViewText4.setLineSpacing(Ui.dp(activity, 3.0f), 1.0f);
                    linearLayoutMacCard.addView(textViewText4);
                    linearLayout.addView(linearLayoutMacCard);
                    TextView textViewText5 = Ui.text(activity, "继续使用即表示你已完全理解并同意以上全部条款。", 12.0f, -7434605);
                    textViewText5.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
                    linearLayout.addView(textViewText5);
                    final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setPositiveButton("同意并开始使用", (DialogInterface.OnClickListener) null).setNegativeButton("暂不", (DialogInterface.OnClickListener) null).create();
                    roundWindow(alertDialogCreate, activity);
                    alertDialogCreate.show();
                    final Button button = alertDialogCreate.getButton(-1);
                    if (button != null) {
                        button.setEnabled(false);
                        button.setText("同意并开始使用 (10s)");
                        H.postDelayed(new Runnable() { // from class: com.hgdj.mod.ClassScanner.7
                            private int left = 10;

                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    int i = this.left - 1;
                                    this.left = i;
                                    if (i > 0) {
                                        button.setText("同意并开始使用 (" + this.left + "s)");
                                        ClassScanner.H.postDelayed(this, 1000L);
                                    } else {
                                        button.setEnabled(true);
                                        button.setText("同意并开始使用");
                                    }
                                } catch (Throwable th) {
                                }
                            }
                        }, 1000L);
                    }
                    alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.ClassScanner.8
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            try {
                                alertDialogCreate.dismiss();
                                boolean unused = ClassScanner.sAwaitDisclaimer = false;
                                ClassScanner.markDisclaimerAgreed();
                                HookKit.log(2, ClassScanner.ClassScannerTag(), "用户同意免责声明，开始适配扫描");
                                ClassScanner.showProgress(activity);
                                ClassScanner.startScan(activity.getClass().getClassLoader());
                            } catch (Throwable th) {
                                HookKit.log(2, ClassScanner.ClassScannerTag(), "开始使用处理失败 " + th);
                            }
                        }
                    });
                    alertDialogCreate.getButton(-2).setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.ClassScanner.9
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            try {
                                alertDialogCreate.dismiss();
                                boolean unused = ClassScanner.sAwaitDisclaimer = false;
                                HookKit.log(2, ClassScanner.ClassScannerTag(), "用户拒绝免责声明，本次不扫描");
                            } catch (Throwable th) {
                            }
                        }
                    });
                }
            } catch (Throwable th) {
                HookKit.log(2, ClassScannerTag(), "免责声明弹窗失败 " + th);
            }
        }
    }

    private static void scheduleResultPopup() {
        H.postDelayed(new Runnable() { // from class: com.hgdj.mod.ClassScanner.10
            private int attempts;

            @Override // java.lang.Runnable
            public void run() {
                this.attempts++;
                try {
                    if (ClassScanner.sShownSuccess || ClassScanner.sAwaitDisclaimer) {
                        return;
                    }
                    Activity activity = ClassScanner.topActivity();
                    if (activity != null && !activity.isFinishing() && activity.getWindow() != null) {
                        if (ClassScanner.showResult(activity)) {
                            boolean unused = ClassScanner.sUiShown = true;
                            boolean unused2 = ClassScanner.sShownSuccess = true;
                            HookKit.log(2, ClassScanner.ClassScannerTag(), "兜底弹窗已显示（尝试#" + this.attempts + "，延迟 " + ((((double) this.attempts) * 1.0d) + 3.0d) + "s）");
                            return;
                        }
                        HookKit.log(2, ClassScanner.ClassScannerTag(), "兜底弹窗尝试#" + this.attempts + " showResult 返回 false");
                    } else {
                        HookKit.log(2, ClassScanner.ClassScannerTag(), "兜底弹窗尝试#" + this.attempts + " 暂无可用 Activity (" + (activity == null ? Config.SPONSOR_CODE : "not-ready") + ")");
                    }
                    if (this.attempts < 20) {
                        ClassScanner.H.postDelayed(this, 1000L);
                    } else {
                        HookKit.log(2, ClassScanner.ClassScannerTag(), "兜底弹窗 20 次尝试结束，放弃");
                    }
                } catch (Throwable th) {
                    HookKit.log(2, ClassScanner.ClassScannerTag(), "兜底弹窗异常#" + this.attempts + " " + th);
                }
            }
        }, 3000L);
    }

    
    public static Activity topActivity() {
        try {
            Object objInvoke = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", new Class[0]).invoke(null, new Object[0]);
            if (objInvoke == null) {
                return null;
            }
            Field declaredField = objInvoke.getClass().getDeclaredField("mActivities");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(objInvoke);
            if (obj instanceof ArrayMap) {
                ArrayMap arrayMap = (ArrayMap) obj;
                for (int size = arrayMap.size() - 1; size >= 0; size--) {
                    Object objValueAt = arrayMap.valueAt(size);
                    if (objValueAt != null) {
                        Object field = readField(objValueAt, "activity");
                        if (field instanceof Activity) {
                            Activity activity = (Activity) field;
                            try {
                                if (!activity.isFinishing()) {
                                    return activity;
                                }
                            } catch (Throwable th) {
                                return activity;
                            }
                        } else {
                            continue;
                        }
                    }
                }
            }
        } catch (Throwable th2) {
        }
        return null;
    }

    private static Object readField(Object obj, String str) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.get(obj);
        } catch (Throwable th) {
            return null;
        }
    }

    
    public static void showProgress(final Activity activity) {
        try {
            if (sAwaitDisclaimer) {
                return;
            }
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 8.0f));
            linearLayout.addView(Ui.macHeaderMac(activity, "正在适配"));
            TextView textViewText = Ui.text(activity, "按功能逐项体检红果内部结构，请稍候…", 12.5f, -7434605);
            textViewText.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 10.0f));
            linearLayout.addView(textViewText);
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            final TextView textViewText2 = Ui.text(activity, sDone + " / " + sTotal, 22.0f, -50384);
            textViewText2.setTypeface(Typeface.DEFAULT_BOLD);
            textViewText2.setGravity(17);
            linearLayoutMacCard.addView(textViewText2);
            final ProgressBar progressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(sTotal);
            progressBar.setProgress(sDone);
            Ui.iosProgress(progressBar, activity, -16745729);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, Ui.dp(activity, 6.0f));
            layoutParams.topMargin = Ui.dp(activity, 10.0f);
            layoutParams.bottomMargin = Ui.dp(activity, 10.0f);
            linearLayoutMacCard.addView(progressBar, layoutParams);
            final TextView textViewText3 = Ui.text(activity, "检查: " + (sCurrentLabel == null ? Config.SPONSOR_CODE : sCurrentLabel), 11.5f, -7434605);
            linearLayoutMacCard.addView(textViewText3);
            linearLayout.addView(linearLayoutMacCard);
            TextView textViewText4 = Ui.text(activity, "扫描完成后请重启红果以加载功能。", 11.5f, -7434605);
            textViewText4.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 2.0f), 0, 0);
            linearLayout.addView(textViewText4);
            final AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setCancelable(false).create();
            roundWindow(alertDialogCreate, activity);
            try {
                alertDialogCreate.show();
                H.postDelayed(new Runnable() { // from class: com.hgdj.mod.ClassScanner.11
                    private boolean scanDone = false;
                    private long doneAt = 0;

                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (ClassScanner.sScanning) {
                                textViewText2.setText(ClassScanner.sDone + " / " + ClassScanner.sTotal);
                                progressBar.setProgress(ClassScanner.sDone);
                                textViewText3.setText("检查: " + (ClassScanner.sCurrentLabel == null ? Config.SPONSOR_CODE : ClassScanner.sCurrentLabel));
                            } else {
                                if (!this.scanDone) {
                                    this.scanDone = true;
                                    this.doneAt = System.currentTimeMillis();
                                    textViewText2.setText(ClassScanner.sTotal + " / " + ClassScanner.sTotal);
                                    progressBar.setProgress(ClassScanner.sTotal);
                                    textViewText3.setText("扫描完成，正在整理结果…");
                                }
                                if (System.currentTimeMillis() - this.doneAt >= 1200) {
                                    try {
                                        alertDialogCreate.dismiss();
                                    } catch (Throwable th) {
                                    }
                                    ClassScanner.showResult(activity);
                                    return;
                                }
                            }
                        } catch (Throwable th2) {
                        }
                        ClassScanner.H.postDelayed(this, 120L);
                    }
                }, 120L);
            } catch (Throwable th) {
                HookKit.log(2, ClassScannerTag(), "进度窗 show 失败 " + th);
            }
        } catch (Throwable th2) {
            HookKit.log(2, ClassScannerTag(), "进度窗失败 " + th2);
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public static void showDetail(Activity activity) {
        String str;
        String[] strArr;
        int i;
        Target[] targetArr;
        boolean z;
        String str2;
        String str3;
        String str4;
        String str5;
        int i2;
        if (activity != null) {
            char c = 2;
            try {
                if (!activity.isFinishing() && activity.getWindow() != null) {
                    LinearLayout linearLayout = new LinearLayout(activity);
                    int i3 = 1;
                    linearLayout.setOrientation(1);
                    linearLayout.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 8.0f));
                    linearLayout.addView(Ui.macHeaderMac(activity, "适配详情"));
                    TextView textViewText = Ui.text(activity, "宿主 红果 " + hostVersion(activity) + "（" + hostVersionCode(activity) + "）\u3000模块 v4.9", 12.0f, -7434605);
                    int i4 = 0;
                    textViewText.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 10.0f));
                    linearLayout.addView(textViewText);
                    ScrollView scrollView = new ScrollView(activity);
                    LinearLayout linearLayout2 = new LinearLayout(activity);
                    linearLayout2.setOrientation(1);
                    scrollView.addView(linearLayout2);
                    scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, Ui.dp(activity, 340.0f)));
                    String[] strArr2 = FEATURES;
                    int length = strArr2.length;
                    boolean z2 = true;
                    int i5 = 0;
                    while (i5 < length) {
                        String str6 = strArr2[i5];
                        int[] iArrFeatureStat = featureStat(str6);
                        if (iArrFeatureStat[i4] == 0) {
                            strArr = strArr2;
                            i = length;
                        } else {
                            int i6 = iArrFeatureStat[3] == 0 ? i3 : i4;
                            StringBuilder sb = new StringBuilder();
                            if (i6 != 0) {
                                str = "✓ ";
                            } else {
                                str = iArrFeatureStat[i3] > 0 ? "⚠ " : "✗ ";
                            }
                            TextView textViewText2 = Ui.text(activity, sb.append(str).append(str6).append("\u3000").append(iArrFeatureStat[i3]).append("/").append(iArrFeatureStat[i4]).append(iArrFeatureStat[c] > 0 ? "（动态 " + iArrFeatureStat[c] + "）" : Config.SPONSOR_CODE).toString(), 13.0f, i6 != 0 ? -13318311 : -50384);
                            textViewText2.setTypeface(Typeface.DEFAULT_BOLD);
                            textViewText2.setPadding(i4, z2 ? i4 : Ui.dp(activity, 9.0f), i4, Ui.dp(activity, 2.0f));
                            linearLayout2.addView(textViewText2);
                            String strFeatureDepend = featureDepend(str6);
                            String str7 = "   ";
                            if (strFeatureDepend != null && strFeatureDepend.length() > 0) {
                                TextView textViewText3 = Ui.text(activity, "   " + strFeatureDepend, 11.0f, -7434605);
                                textViewText3.setPadding(i4, Ui.dp(activity, 1.0f), i4, Ui.dp(activity, 3.0f));
                                linearLayout2.addView(textViewText3);
                            }
                            Target[] targetArr2 = TARGETS;
                            int length2 = targetArr2.length;
                            int i7 = i4;
                            while (i7 < length2) {
                                Target target = targetArr2[i7];
                                if (featureOf(target.key).equals(str6)) {
                                    String str8 = target.resolved;
                                    String strHowOf = howOf(target.key);
                                    if (str8 == null) {
                                        targetArr = targetArr2;
                                        z = target.spare;
                                        StringBuilder sbAppend = new StringBuilder().append(str7);
                                        if (str8 != null) {
                                            str2 = "✓ ";
                                        } else if (z) {
                                            str2 = "— ";
                                        } else {
                                            str2 = "✗ ";
                                        }
                                        StringBuilder sbAppend2 = sbAppend.append(str2).append(target.label);
                                        if (str8 != null) {
                                            str3 = "\u3000" + shortCls(str8);
                                        } else {
                                            str3 = Config.SPONSOR_CODE;
                                        }
                                        StringBuilder sbAppend3 = sbAppend2.append(str3);
                                        if (strHowOf == null) {
                                            str4 = Config.SPONSOR_CODE;
                                        } else {
                                            str4 = "\u3000[" + strHowOf + "]";
                                        }
                                        StringBuilder sbAppend4 = sbAppend3.append(str4);
                                        if (z) {
                                            str5 = "\u3000[备用项：本版本没有，其它版本用 " + target.known + "]";
                                        } else {
                                            str5 = Config.SPONSOR_CODE;
                                        }
                                        String string = sbAppend4.append(str5).toString();
                                        if (str8 == null) {
                                            if (z) {
                                                i2 = -7434605;
                                            } else {
                                                i2 = -50384;
                                            }
                                        } else if (howIsDynamic(strHowOf)) {
                                            i2 = -13318311;
                                        } else {
                                            i2 = -12829629;
                                        }
                                        TextView textViewText4 = Ui.text(activity, string, 11.5f, i2);
                                        textViewText4.setPadding(0, Ui.dp(activity, 1.0f), 0, Ui.dp(activity, 1.0f));
                                        linearLayout2.addView(textViewText4);
                                    } else {
                                        targetArr = targetArr2;
                                    }
                                    StringBuilder sbAppend5 = new StringBuilder().append(str7);
                                    if (str8 != null) {
                                        str2 = "✓ ";
                                    } else if (z) {
                                        str2 = "— ";
                                    } else {
                                        str2 = "✗ ";
                                    }
                                    StringBuilder sbAppend6 = sbAppend5.append(str2).append(target.label);
                                    if (str8 != null) {
                                        str3 = "\u3000" + shortCls(str8);
                                    } else {
                                        str3 = Config.SPONSOR_CODE;
                                    }
                                    StringBuilder sbAppend7 = sbAppend6.append(str3);
                                    if (strHowOf == null) {
                                        str4 = Config.SPONSOR_CODE;
                                    } else {
                                        str4 = "\u3000[" + strHowOf + "]";
                                    }
                                    StringBuilder sbAppend8 = sbAppend7.append(str4);
                                    if (z) {
                                        str5 = "\u3000[备用项：本版本没有，其它版本用 " + target.known + "]";
                                    } else {
                                        str5 = Config.SPONSOR_CODE;
                                    }
                                    String string2 = sbAppend8.append(str5).toString();
                                    if (str8 == null) {
                                        if (z) {
                                            i2 = -7434605;
                                        } else {
                                            i2 = -50384;
                                        }
                                    } else if (howIsDynamic(strHowOf)) {
                                        i2 = -13318311;
                                    } else {
                                        i2 = -12829629;
                                    }
                                    TextView textViewText5 = Ui.text(activity, string2, 11.5f, i2);
                                    textViewText5.setPadding(0, Ui.dp(activity, 1.0f), 0, Ui.dp(activity, 1.0f));
                                    linearLayout2.addView(textViewText5);
                                } else {
                                    targetArr = targetArr2;
                                    strArr2 = strArr2;
                                    length = length;
                                    str7 = str7;
                                }
                                i7++;
                                targetArr2 = targetArr;
                                str6 = str6;
                                strArr2 = strArr2;
                                length = length;
                                str7 = str7;
                            }
                            strArr = strArr2;
                            i = length;
                            z2 = false;
                        }
                        i5++;
                        strArr2 = strArr;
                        length = i;
                        c = 2;
                        i3 = 1;
                        i4 = 0;
                    }
                    TextView textViewText6 = Ui.text(activity, "✓ 不需要适配的功能（运行时动态识别，升级不影响）", 13.0f, -13318311);
                    textViewText6.setTypeface(Typeface.DEFAULT_BOLD);
                    textViewText6.setPadding(0, Ui.dp(activity, 10.0f), 0, Ui.dp(activity, 2.0f));
                    linearLayout2.addView(textViewText6);
                    for (String[] strArr3 : RUNTIME_FEATURES) {
                        TextView textViewText7 = Ui.text(activity, "   · " + strArr3[0] + "\u3000" + strArr3[1], 11.0f, -7434605);
                        textViewText7.setPadding(0, Ui.dp(activity, 1.0f), 0, Ui.dp(activity, 1.0f));
                        linearLayout2.addView(textViewText7);
                    }
                    List<String> listSpareMissLabels = spareMissLabels();
                    if (!listSpareMissLabels.isEmpty()) {
                        TextView textViewText8 = Ui.text(activity, "— 备用项（本版本没有，其它版本才用）", 12.0f, -7434605);
                        textViewText8.setTypeface(Typeface.DEFAULT_BOLD);
                        textViewText8.setPadding(0, Ui.dp(activity, 10.0f), 0, Ui.dp(activity, 2.0f));
                        linearLayout2.addView(textViewText8);
                        for (int i8 = 0; i8 < listSpareMissLabels.size(); i8++) {
                            TextView textViewText9 = Ui.text(activity, "   · " + listSpareMissLabels.get(i8), 11.0f, -7434605);
                            textViewText9.setPadding(0, Ui.dp(activity, 1.0f), 0, Ui.dp(activity, 1.0f));
                            linearLayout2.addView(textViewText9);
                        }
                    }
                    LinearLayout linearLayoutMacCard = Ui.macCard(activity);
                    linearLayoutMacCard.addView(scrollView);
                    linearLayout.addView(linearLayoutMacCard);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setPositiveButton("关闭", (DialogInterface.OnClickListener) null).create();
                    roundWindow(alertDialogCreate, activity);
                    alertDialogCreate.show();
                }
            } catch (Throwable th) {
                HookKit.log(2, ClassScannerTag(), "适配详情窗失败 " + th);
            }
        }
    }

    
    public static boolean showResult(Activity activity) {
        String str;
        try {
            char c = 1;
            if (sResultShown) {
                return true;
            }
            if (sAwaitDisclaimer) {
                return false;
            }
            if (activity != null && !activity.isFinishing() && activity.getWindow() != null) {
                Target[] targetArr = TARGETS;
                int length = targetArr.length;
                int i = 0;
                int i2 = 0;
                int i3 = 0;
                int i4 = 0;
                int i5 = 0;
                for (Target target : targetArr) {
                    if (target.spare) {
                        i++;
                    } else {
                        if (target.required) {
                            i2++;
                        }
                        if (target.resolved != null) {
                            i3++;
                            if (target.required) {
                                i4++;
                            }
                            if (howIsDynamic(howOf(target.key))) {
                                i5++;
                            }
                        }
                    }
                }
                boolean zIsEmpty = sFailedLabels.isEmpty();
                LinearLayout linearLayout = new LinearLayout(activity);
                linearLayout.setOrientation(1);
                linearLayout.setPadding(Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 20.0f), Ui.dp(activity, 8.0f));
                linearLayout.addView(Ui.macHeaderMac(activity, "适配结果"));
                TextView textViewText = Ui.text(activity, "宿主 红果 " + hostVersion(activity) + "（" + hostVersionCode(activity) + "）\u3000模块 v4.9", 12.0f, -7434605);
                textViewText.setPadding(0, Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 10.0f));
                linearLayout.addView(textViewText);
                LinearLayout linearLayoutMacCard = Ui.macCard(activity);
                TextView textViewText2 = Ui.text(activity, i3 + " / " + (length - i), 24.0f, zIsEmpty ? -13318311 : -50384);
                textViewText2.setTypeface(Typeface.DEFAULT_BOLD);
                textViewText2.setGravity(17);
                linearLayoutMacCard.addView(textViewText2);
                TextView textViewText3 = Ui.text(activity, "特征项已适配", 11.5f, -7434605);
                textViewText3.setGravity(17);
                textViewText3.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
                linearLayoutMacCard.addView(textViewText3);
                TextView textViewText4 = Ui.text(activity, "必需项 " + i4 + " / " + i2 + "\u3000·\u3000动态适配 " + i5 + " 项", 12.5f, zIsEmpty ? -13318311 : -50384);
                textViewText4.setTypeface(Typeface.DEFAULT_BOLD);
                textViewText4.setGravity(17);
                textViewText4.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
                linearLayoutMacCard.addView(textViewText4);
                linearLayout.addView(linearLayoutMacCard);
                ScrollView scrollView = new ScrollView(activity);
                LinearLayout linearLayout2 = new LinearLayout(activity);
                linearLayout2.setOrientation(1);
                scrollView.addView(linearLayout2);
                int i6 = 2;
                for (String str2 : FEATURES) {
                    if (featureStat(str2)[0] != 0) {
                        i6 += 2;
                    }
                }
                scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.min(Ui.dp(activity, 8.0f) + (i6 * Ui.dp(activity, 19.0f)), Ui.dp(activity, 210.0f))));
                String[] strArr = FEATURES;
                int length2 = strArr.length;
                int i7 = 0;
                boolean z = true;
                while (i7 < length2) {
                    String str3 = strArr[i7];
                    int[] iArrFeatureStat = featureStat(str3);
                    if (iArrFeatureStat[0] != 0) {
                        char c2 = iArrFeatureStat[3] == 0 ? c : (char) 0;
                        TextView textViewText5 = Ui.text(activity, new StringBuilder().append(c2 != 0 ? "✓ " : iArrFeatureStat[c] > 0 ? "⚠ " : "✗ ").append(str3).append("\u3000").append(iArrFeatureStat[c]).append("/").append(iArrFeatureStat[0]).append(iArrFeatureStat[2] > 0 ? "（动态 " + iArrFeatureStat[2] + "）" : Config.SPONSOR_CODE).toString(), 13.0f, c2 != 0 ? -13318311 : -50384);
                        textViewText5.setTypeface(Typeface.DEFAULT_BOLD);
                        textViewText5.setPadding(0, z ? 0 : Ui.dp(activity, 9.0f), 0, Ui.dp(activity, 2.0f));
                        linearLayout2.addView(textViewText5);
                        z = false;
                    }
                    i7++;
                    c = 1;
                }
                int i8 = -13318311;
                TextView textViewText6 = Ui.text(activity, "✓ 不需要适配的功能\u3000" + RUNTIME_FEATURES.length + " 项（运行时动态识别，升级不影响）", 12.5f, -13318311);
                textViewText6.setTypeface(Typeface.DEFAULT_BOLD);
                textViewText6.setPadding(0, Ui.dp(activity, 9.0f), 0, 0);
                linearLayout2.addView(textViewText6);
                LinearLayout linearLayoutMacCard2 = Ui.macCard(activity);
                linearLayoutMacCard2.addView(scrollView);
                linearLayout.addView(linearLayoutMacCard2);
                if (zIsEmpty) {
                    str = "全部适配成功，重启红果即加载全部功能。";
                } else {
                    str = "有 " + sFailedLabels.size() + " 项没适配到；多数功能有运行时兜底，若某个功能不好用，请用推荐版本红果 " + Config.RECOMMEND_VERSION;
                    i8 = -50384;
                }
                TextView textViewText7 = Ui.text(activity, str, 12.5f, i8);
                textViewText7.setTypeface(Typeface.DEFAULT_BOLD);
                textViewText7.setPadding(Ui.dp(activity, 4.0f), 0, 0, 0);
                linearLayout.addView(textViewText7);
                AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).setPositiveButton("关闭", (DialogInterface.OnClickListener) null).create();
                roundWindow(alertDialogCreate, activity);
                alertDialogCreate.show();
                sResultShown = true;
                return true;
            }
            HookKit.log(2, ClassScannerTag(), "结果窗: Activity 不可用，稍后重试");
            return false;
        } catch (Throwable th) {
            HookKit.log(2, ClassScannerTag(), "结果窗失败（稍后重试）: " + th);
            return false;
        }
    }

    private static void roundWindow(AlertDialog alertDialog, Activity activity) {
        Ui.darkDialog(alertDialog, activity);
    }

    static String hostVersion(Context context) {
        if (context != null) {
            try {
                return context.getPackageManager().getPackageInfo(Config.TARGET, 0).versionName;
            } catch (Throwable th) {
                return null;
            }
        }
        return null;
    }

    public static String hostVersionSafe() {
        if (sCurrentHostVersion != null && !sCurrentHostVersion.isEmpty()) {
            return sCurrentHostVersion;
        }
        try {
            Object objInvoke = Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
            if (objInvoke instanceof Context) {
                Context context = (Context) objInvoke;
                String str = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
                if (str != null && !str.isEmpty()) {
                    sCurrentHostVersion = str;
                    return str;
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    static String hostVersionCode(Context context) {
        try {
            return String.valueOf(context.getPackageManager().getPackageInfo(Config.TARGET, 0).getLongVersionCode());
        } catch (Throwable th) {
            return "?";
        }
    }
}
