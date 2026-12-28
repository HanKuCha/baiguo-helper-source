package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class PlaySpeed {
    private static final String ACTION_C0 = "com.dragon.read.component.shortvideo.impl.moredialog.action.c0";
    private static final String ACT_SERIES = "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity";
    private static final String CTRL_COMPANION = "ba5.c$a";
    private static final String CTRL_HOLDER = "mx0.a";
    private static final String CTRL_IFACE = "ba5.c";
    private static final String ENGINE_CLS = "m5.b";
    private static final long FIX_COOLDOWN_MS = 8000;
    private static final int FIX_IDLE_AFTER = 3;
    private static final long FIX_INTERVAL_IDLE_MS = 3000;
    private static final long FIX_INTERVAL_MS = 1000;
    private static final String ITEM_CLS = "com.dragon.read.component.shortvideo.impl.moredialog.x2";
    private static final String KEY_SPEED_MEM_VAL = "speed_mem_val";
    public static final String NAME = "PlaySpeed";
    private static final String OPT_COMPANION = "com.dragon.read.component.shortvideo.impl.config.PlayerControlPanelOpt$a";
    private static final String PANEL_FE = "com.dragon.read.component.shortvideo.impl.moredialog.f$e";
    private static final String PANEL_H = "com.dragon.read.component.shortvideo.impl.moredialog.ShortSeriesMorePanelDialogV2$h";
    private static final String SMART_PANELS = "com.dragon.read.kmp.smartspeed.SmartSpeedPanelsKt";
    private static final String SOURCE_CLS = "com.dragon.read.component.shortvideo.ssbiz.playback.PlaybackControlSource";
    private static final String SPEED_LAYOUT = "com.dragon.read.component.seriessdk.ui.titlebar.VideoSpeedLayout";
    private static final String SPEED_UTIL = "ba5.n";
    private static final long TOAST_DEDUP_MS = 3000;
    private static volatile int c0Log;
    private static volatile int log175;
    private static volatile int logFix;
    static volatile Context sAppCtx;
    private static volatile Object sCtrl;
    static volatile Activity sCurAct;
    private static volatile int sFixQuiet;
    private static volatile long sLastFix;
    private static volatile long sLastFixMem;
    private static long sLastToastAt;
    private static String sLastToastMsg;
    private static volatile boolean sLoopStarted;
    private static volatile boolean sM1Hooked;
    private static volatile long sMemAtPlay;
    private static volatile int sMemLogCount;
    private static volatile int sMemRestoreLeft;
    private static volatile int sMemToastLogCount;
    private static volatile boolean sMemToastShown;
    private static volatile Method sReadSpeedM;
    private static volatile String sSmartCls;
    private static volatile Object sSmartHook;
    private static volatile int sSmartLog;
    private static volatile boolean sSmartOk;
    private static volatile Object sUnsafe;
    private static final float EXTRA_SPEED = 1.75f;
    static final float[] FIX_OPTS = {0.75f, 1.0f, 1.25f, 1.5f, EXTRA_SPEED, 2.0f, 2.5f, 3.0f};
    private static final Comparator<Object> CMP_DESC = new Comparator<Object>() { // from class: com.hgdj.mod.PlaySpeed.1
        @Override // java.util.Comparator
        public int compare(Object obj, Object obj2) {
            return Float.compare(obj2 instanceof Number ? ((Number) obj2).floatValue() : 0.0f, obj instanceof Number ? ((Number) obj).floatValue() : 0.0f);
        }
    };
    private static final float[] SMART_PATTERN = {3.0f, 2.0f, 1.5f, 1.25f, 1.0f, 0.75f};
    private static final float[] SMART_WITH_175 = {3.0f, 2.0f, EXTRA_SPEED, 1.5f, 1.25f, 1.0f, 0.75f};
    private static volatile String sWriteHow = Config.SPONSOR_CODE;
    private static final Comparator<Object> ITEM_CMP = new Comparator<Object>() { // from class: com.hgdj.mod.PlaySpeed.2
        @Override // java.util.Comparator
        public int compare(Object obj, Object obj2) {
            Float fItemValue = PlaySpeed.itemValue(obj);
            Float fItemValue2 = PlaySpeed.itemValue(obj2);
            return Float.compare(fItemValue == null ? 0.0f : fItemValue.floatValue(), fItemValue2 != null ? fItemValue2.floatValue() : 0.0f);
        }
    };
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final Comparator<Object> CMP = new Comparator<Object>() { // from class: com.hgdj.mod.PlaySpeed.3
        @Override // java.util.Comparator
        public int compare(Object obj, Object obj2) {
            return Float.compare(obj instanceof Number ? ((Number) obj).floatValue() : 0.0f, obj2 instanceof Number ? ((Number) obj2).floatValue() : 0.0f);
        }
    };
    private static volatile float sFixed = -1.0f;
    private static volatile float sCur = -1.0f;
    private static volatile int sFlag = -1;
    private static final Object TOAST_LOCK = new Object();
    private static volatile float sLastToastSpeed = -1.0f;
    private static volatile float sLastRestoreToastSpeed = -1.0f;

    static /* synthetic */ int access$1008() {
        int i = logFix;
        logFix = i + 1;
        return i;
    }

    static /* synthetic */ int access$1308() {
        int i = sFixQuiet;
        sFixQuiet = i + 1;
        return i;
    }

    private static String speedCtrlIface() {
        try {
            String strPick = ClassScanner.pick("speed.ctrl2", CTRL_IFACE);
            return (strPick == null || strPick.isEmpty()) ? CTRL_IFACE : strPick;
        } catch (Throwable th) {
            return CTRL_IFACE;
        }
    }

    private static String speedUtil() {
        try {
            String strPick = ClassScanner.pick("speed.util", SPEED_UTIL);
            return (strPick == null || strPick.isEmpty()) ? SPEED_UTIL : strPick;
        } catch (Throwable th) {
            return SPEED_UTIL;
        }
    }

    private static String speedCtrlCompanion() {
        try {
            String strSpeedCtrlIface = speedCtrlIface();
            if (!strSpeedCtrlIface.endsWith("$a")) {
                strSpeedCtrlIface = strSpeedCtrlIface + "$a";
            }
            return strSpeedCtrlIface;
        } catch (Throwable th) {
            return CTRL_COMPANION;
        }
    }

    private static String smartCls() {
        String strPick;
        String str = SMART_PANELS;
        String str2 = sSmartCls;
        if (str2 != null) {
            return str2;
        }
        try {
            strPick = ClassScanner.pick("speed.smart", SMART_PANELS);
        } catch (Throwable th) {
            strPick = SMART_PANELS;
        }
        if (strPick != null) {
            str = strPick;
        }
        sSmartCls = str;
        return str;
    }

    private static String dyn(String str, String str2) {
        try {
            return ClassScanner.pick(str, str2);
        } catch (Throwable th) {
            return str2;
        }
    }

    private static void unhookSmartList() {
        Object obj = sSmartHook;
        if (obj == null) {
            return;
        }
        sSmartHook = null;
        HookKit.unhook(obj);
        log("智能面板：档位表已确认，摘掉 listOf 兜底 hook（消掉全局热点）");
    }

    private static void smartLog(String str) {
        if (sSmartLog < 60) {
            sSmartLog++;
            qlog(str);
        }
    }

    private static void fixSmartSpeedPanels(ClassLoader classLoader) {
        if (sSmartOk) {
            unhookSmartList();
            return;
        }
        if (extra175Enabled()) {
            try {
                String strSmartCls = smartCls();
                Class<?> clsLoadClass = HookKit.loadClass(classLoader, strSmartCls);
                if (clsLoadClass == null) {
                    smartLog("智能面板：没找到 " + strSmartCls);
                    return;
                }
                Field declaredField = clsLoadClass.getDeclaredField("a");
                declaredField.setAccessible(true);
                Object obj = declaredField.get(null);
                if (obj == null) {
                    smartLog("智能面板：档位表 a 是 null");
                    return;
                }
                if (listHas175(obj)) {
                    sSmartOk = true;
                    smartLog("智能面板：档位表已含 1.75x（" + listSize(obj) + " 档）→ " + obj);
                    unhookSmartList();
                    return;
                }
                smartLog("智能面板：档位表 = " + obj.getClass().getName() + " " + obj + "（字段修饰符 0x" + Integer.toHexString(declaredField.getModifiers()) + "）");
                if (obj instanceof List) {
                    try {
                        List list = (List) obj;
                        list.add(Float.valueOf(EXTRA_SPEED));
                        Collections.sort(list, CMP_DESC);
                        sSmartOk = true;
                        smartLog("智能面板：已补 1.75x（改原列表）→ " + list);
                        unhookSmartList();
                        return;
                    } catch (Throwable th) {
                        smartLog("智能面板：原列表不可变（" + th + "），改用换引用");
                    }
                }
                ArrayList arrayList = new ArrayList();
                if (obj instanceof List) {
                    arrayList.addAll((List) obj);
                }
                arrayList.add(Float.valueOf(EXTRA_SPEED));
                Collections.sort(arrayList, CMP_DESC);
                boolean zWriteStaticField = writeStaticField(declaredField, arrayList);
                Object obj2 = zWriteStaticField ? readStatic(declaredField) : null;
                if (zWriteStaticField && listHas175(obj2)) {
                    sSmartOk = true;
                    smartLog("智能面板：已补 1.75x（换引用 · " + sWriteHow + "）→ " + obj2);
                    unhookSmartList();
                    return;
                }
                smartLog("智能面板：补 1.75x 失败 —— 静态 final 字段写不进去（最后试到「" + sWriteHow + "」），只能等 listOf 兜底通道下一次建表");
            } catch (Throwable th2) {
                smartLog("智能面板：补 1.75x 异常 " + th2);
            }
        }
    }

    private static boolean listHas175(Object obj) {
        if (!(obj instanceof List)) {
            return false;
        }
        for (Object obj2 : (List) obj) {
            if ((obj2 instanceof Number) && Math.abs(((Number) obj2).floatValue() - EXTRA_SPEED) < 0.001f) {
                return true;
            }
        }
        return false;
    }

    private static int listSize(Object obj) {
        if (obj instanceof List) {
            return ((List) obj).size();
        }
        return -1;
    }

    private static Object readStatic(Field field) {
        try {
            return field.get(null);
        } catch (Throwable th) {
            return null;
        }
    }

    private static boolean writeStaticField(Field field, Object obj) {
        try {
            field.set(null, obj);
            sWriteHow = "普通 set";
            return true;
        } catch (Throwable th) {
            smartLog("写静态字段·①普通 set 失败：" + th);
            Object objUnsafe = unsafe();
            if (objUnsafe != null) {
                try {
                    Method method = objUnsafe.getClass().getMethod("staticFieldBase", Field.class);
                    Method method2 = objUnsafe.getClass().getMethod("staticFieldOffset", Field.class);
                    Method method3 = objUnsafe.getClass().getMethod("putObject", Object.class, Long.TYPE, Object.class);
                    method.setAccessible(true);
                    method2.setAccessible(true);
                    method3.setAccessible(true);
                    method3.invoke(objUnsafe, method.invoke(objUnsafe, field), Long.valueOf(((Number) method2.invoke(objUnsafe, field)).longValue()), obj);
                    sWriteHow = "Unsafe.putObject";
                    return true;
                } catch (Throwable th2) {
                    smartLog("写静态字段·②Unsafe 失败：" + th2);
                    Field declaredField = Field.class.getDeclaredField("accessFlags");
                    declaredField.setAccessible(true);
                    declaredField.setInt(field, field.getModifiers() & (-17));
                    field.set(null, obj);
                    sWriteHow = "accessFlags";
                    return true;
                }
            }
            smartLog("写静态字段·②拿不到 Unsafe 单例（theUnsafe / THE_ONE 都没取到）");
            try {
                Field declaredField2 = Field.class.getDeclaredField("accessFlags");
                declaredField2.setAccessible(true);
                declaredField2.setInt(field, field.getModifiers() & (-17));
                field.set(null, obj);
                sWriteHow = "accessFlags";
                return true;
            } catch (Throwable th3) {
                smartLog("写静态字段·③accessFlags 失败：" + th3);
                try {
                    Field declaredField3 = Field.class.getDeclaredField("modifiers");
                    declaredField3.setAccessible(true);
                    declaredField3.setInt(field, field.getModifiers() & (-17));
                    field.set(null, obj);
                    sWriteHow = "modifiers(老机型)";
                    return true;
                } catch (Throwable th4) {
                    smartLog("写静态字段·④modifiers 失败：" + th4);
                    return false;
                }
            }
        }
    }

    private static Object unsafe() {
        Object obj = sUnsafe;
        if (obj != null) {
            return obj;
        }
        String[] strArr = {"sun.misc.Unsafe", "jdk.internal.misc.Unsafe"};
        String[] strArr2 = {"theUnsafe", "THE_ONE"};
        for (int i = 0; i < 2; i++) {
            String str = strArr[i];
            for (int i2 = 0; i2 < 2; i2++) {
                try {
                    Field declaredField = Class.forName(str, false, ClassLoader.getSystemClassLoader()).getDeclaredField(strArr2[i2]);
                    declaredField.setAccessible(true);
                    Object obj2 = declaredField.get(null);
                    if (obj2 != null) {
                        sUnsafe = obj2;
                        return obj2;
                    }
                    continue;
                } catch (Throwable th) {
                }
            }
        }
        return null;
    }

    private static void installSmartListArgFix(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "kotlin.collections.CollectionsKt");
            if (clsLoadClass == null) {
                log("没找到 kotlin.collections.CollectionsKt，智能面板补档兜底通道不可用");
                return;
            }
            sSmartHook = HookKit.hookBeforeExactHandle(clsLoadClass, "listOf", new Class[]{Object[].class}, new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda8
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    PlaySpeed.lambda$installSmartListArgFix$0(chain);
                }
            });
            Object obj = sSmartHook;
            log("已挂：智能面板兜底通道 CollectionsKt.listOf(Object[]) → " + (obj != null ? 1 : 0));
            if (obj == null) {
                return;
            }
            try {
                String strSmartCls = smartCls();
                if (classLoader == null) {
                    classLoader = ClassLoader.getSystemClassLoader();
                }
                Class.forName(strSmartCls, true, classLoader);
                log("已强制初始化 " + strSmartCls + "（让档位表带上 1.75x）");
            } catch (Throwable th) {
                log("强制初始化智能面板档位表失败：" + th);
            }
        } catch (Throwable th2) {
            log("智能面板兜底通道挂载失败：" + th2);
        }
    }

    static /* synthetic */ void lambda$installSmartListArgFix$0(HookKit.Chain chain) {
        List<Object> listArgs;
        if (sSmartOk || !extra175Enabled() || (listArgs = chain.args()) == null || listArgs.size() != 1) {
            return;
        }
        Object obj = listArgs.get(0);
        if (obj instanceof Object[]) {
            Object[] objArr = (Object[]) obj;
            if (objArr.length != SMART_PATTERN.length) {
                return;
            }
            for (int i = 0; i < objArr.length; i++) {
                Object obj2 = objArr[i];
                if (!(obj2 instanceof Number) || Math.abs(((Number) obj2).floatValue() - SMART_PATTERN[i]) > 0.001f) {
                    return;
                }
            }
            int length = SMART_WITH_175.length;
            Object[] objArr2 = new Object[length];
            for (int i2 = 0; i2 < length; i2++) {
                objArr2[i2] = Float.valueOf(SMART_WITH_175[i2]);
            }
            chain.setArg(0, objArr2);
            log("智能面板：兜底通道命中（listOf 入参 → 7 档含 1.75x）");
        }
    }

    static void resetMemToast() {
        sMemToastShown = false;
    }

    private static void memToastLog(String str) {
        try {
            if (sMemToastLogCount >= 80) {
                return;
            }
            sMemToastLogCount++;
            RemoveFeedVideoAds.coreLog(NAME, "[记忆吐司] " + str);
        } catch (Throwable th) {
        }
    }

    private static void armMemRestore(boolean z) {
        sMemRestoreLeft = 6;
        if (z) {
            memToastLog("arm 新周期（不重置提示开关）left=" + sMemRestoreLeft + " shown=" + sMemToastShown);
        }
        boostFixLoop();
    }

    
    public static int flags() {
        int i = sFlag;
        if (i >= 0) {
            return i;
        }
        try {
            Map<String, String> all = ConfigIO.readAll();
            int i2 = (all == null || ConfigIO.getBoolean(all, Config.KEY_SPEED_175, Config.def(Config.KEY_SPEED_175))) ? 1 : 0;
            if (all != null && ConfigIO.getBoolean(all, Config.KEY_SPEED_FIX, Config.def(Config.KEY_SPEED_FIX))) {
                i2 |= 2;
            }
            if (all == null || ConfigIO.getBoolean(all, Config.KEY_SPEED_MEM, Config.def(Config.KEY_SPEED_MEM))) {
                i2 |= 4;
            }
            sFlag = i2;
            return i2;
        } catch (Throwable th) {
            return 7;
        }
    }

    private PlaySpeed() {
    }

    public static void setAppContext(Context context) {
        if (context != null) {
            sAppCtx = context;
        }
    }

    private static Context mainAppContext() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, new Object[0]);
        } catch (Throwable th) {
            return null;
        }
    }

    public static void install(ClassLoader classLoader) {
        installPanel175(classLoader);
        installSpeedFix(classLoader);
        startFixLoop(classLoader);
    }

    
    public static void log(String str) {
        RemoveFeedVideoAds.adLog(NAME, str, true);
    }

    private static void qlog(String str) {
        RemoveFeedVideoAds.insQuiet(NAME, str);
    }

    private static void installPanel175(final ClassLoader classLoader) {
        installSmartListArgFix(classLoader);
        fixSmartSpeedPanels(classLoader);
        try {
            String strDyn = dyn("speed.opt", OPT_COMPANION);
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, strDyn);
            if (clsLoadClass == null) {
                log("没找到倍速配置入口（动态定位也没命中）：" + strDyn);
            } else {
                log("已挂：倍速配置 a() 返回时补 1.75x（hook x" + HookKit.hookAllAfterByName(clsLoadClass, "a", new HookKit.After() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        PlaySpeed.lambda$installPanel175$1(obj, obj2, list);
                    }
                }) + "）");
            }
        } catch (Throwable th) {
            log("a() hook 失败：" + th);
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, ACT_SERIES);
            if (clsLoadClass2 == null) {
                log("没找到短剧播放页 com.dragon.read.component.shortvideo.impl.ShortSeriesActivity，主动补档不可用");
                return;
            }
            HookKit.hookAfter(clsLoadClass2, "onResume", new HookKit.After() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda1
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    PlaySpeed.lambda$installPanel175$3(classLoader, obj, obj2, list);
                }
            });
            log("已挂：进播放页时主动补一次 1.75x（兜底）");
            try {
                String strDyn2 = dyn("speed.panelitem", PANEL_H);
                Class<?> clsLoadClass3 = HookKit.loadClass(classLoader, strDyn2);
                if (clsLoadClass3 == null) {
                    log("没找到倍速面板（动态定位也没命中）：" + strDyn2);
                } else {
                    HookKit.hookAllConstructors(clsLoadClass3, new HookKit.After() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda2
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            PlaySpeed.lambda$installPanel175$4(classLoader, obj, obj2, list);
                        }
                    });
                    log("已挂：倍速面板 $h 构造后补 1.75x");
                }
            } catch (Throwable th2) {
                log("$h 面板补档挂载失败：" + th2);
            }
            try {
                String strDyn3 = dyn("speed.panelitem2", PANEL_FE);
                Class<?> clsLoadClass4 = HookKit.loadClass(classLoader, strDyn3);
                if (clsLoadClass4 == null) {
                    log("没找到倍速选择面板（动态定位也没命中）：" + strDyn3);
                } else {
                    log("已挂：倍速面板 f$e 构造后补 1.75x（x" + HookKit.hookAllConstructors(clsLoadClass4, new HookKit.After() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda3
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            PlaySpeed.lambda$installPanel175$5(classLoader, obj, obj2, list);
                        }
                    }) + "）");
                }
            } catch (Throwable th3) {
                log("f$e 补档挂载失败：" + th3);
            }
            try {
                String strDyn4 = dyn("speed.actionc0", ACTION_C0);
                Class<?> clsLoadClass5 = HookKit.loadClass(classLoader, strDyn4);
                if (clsLoadClass5 == null) {
                    log("没找到更多面板倍速项（动态定位也没命中）：" + strDyn4);
                } else {
                    int iHookAllByName = HookKit.hookAllByName(clsLoadClass5, "h", new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda4
                        @Override // com.hgdj.mod.HookKit.Before
                        public final void call(HookKit.Chain chain) {
                            PlaySpeed.lambda$installPanel175$6(classLoader, chain);
                        }
                    }, true);
                    log("已挂：更多面板倍速列表 h() 替换 x" + iHookAllByName);
                    qlog("已挂：更多面板倍速列表 h() 替换 x" + iHookAllByName + "（" + strDyn4 + "）");
                }
            } catch (Throwable th4) {
                log("更多面板倍速列表替换挂载失败：" + th4);
            }
            try {
                Class<?> clsLoadClass6 = HookKit.loadClass(classLoader, smartCls());
                if (clsLoadClass6 == null) {
                    log("没找到智能倍速面板 " + smartCls());
                } else {
                    log("已挂：智能倍速面板 p() 显示前补档 x" + HookKit.hookAllByName(clsLoadClass6, "p", new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda5
                        @Override // com.hgdj.mod.HookKit.Before
                        public final void call(HookKit.Chain chain) {
                            PlaySpeed.lambda$installPanel175$7(classLoader, chain);
                        }
                    }));
                }
            } catch (Throwable th5) {
                log("智能倍速面板 p() 挂载失败：" + th5);
            }
        } catch (Throwable th6) {
            log("onResume 兜底挂载失败：" + th6);
        }
    }

    static /* synthetic */ void lambda$installPanel175$1(Object obj, Object obj2, List list) {
        if (extra175Enabled() && obj2 != null) {
            ensure175On(obj2);
        }
    }

    static /* synthetic */ void lambda$installPanel175$3(final ClassLoader classLoader, Object obj, Object obj2, List list) {
        if (extra175Enabled()) {
            long[] jArr = {0, 1200, 3000};
            for (int i = 0; i < 3; i++) {
                try {
                    H.postDelayed(new Runnable() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda7
                        @Override // java.lang.Runnable
                        public final void run() {
                            PlaySpeed.lambda$installPanel175$2(classLoader);
                        }
                    }, jArr[i]);
                } catch (Throwable th) {
                }
            }
        }
    }

    static /* synthetic */ void lambda$installPanel175$2(ClassLoader classLoader) {
        pullAndFix(classLoader);
        fixSmartSpeedPanels(classLoader);
    }

    static /* synthetic */ void lambda$installPanel175$4(ClassLoader classLoader, Object obj, Object obj2, List list) {
        if (extra175Enabled()) {
            ensure175OnPanelH(obj, classLoader);
        }
    }

    static /* synthetic */ void lambda$installPanel175$5(ClassLoader classLoader, Object obj, Object obj2, List list) {
        if (extra175Enabled()) {
            ensure175OnPanelH(obj, classLoader);
        }
    }

    static /* synthetic */ void lambda$installPanel175$6(ClassLoader classLoader, HookKit.Chain chain) {
        List<Object> listSpeedListWith175;
        if (extra175Enabled() && (listSpeedListWith175 = speedListWith175(classLoader)) != null && listSpeedListWith175.size() > 0) {
            chain.skipWith(listSpeedListWith175);
        }
    }

    static /* synthetic */ void lambda$installPanel175$7(ClassLoader classLoader, HookKit.Chain chain) {
        if (sSmartOk) {
            return;
        }
        fixSmartSpeedPanels(classLoader);
    }

    private static List<Object> speedListWith175(ClassLoader classLoader) {
        int i;
        ArrayList arrayList = new ArrayList();
        boolean z = true;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, dyn("speed.opt", OPT_COMPANION));
            if (clsLoadClass != null) {
                Method declaredMethod = clsLoadClass.getDeclaredMethod("a", new Class[0]);
                declaredMethod.setAccessible(true);
                Object objInvoke = declaredMethod.invoke(null, new Object[0]);
                if (objInvoke != null) {
                    Field declaredField = objInvoke.getClass().getDeclaredField("playrateList");
                    declaredField.setAccessible(true);
                    Object obj = declaredField.get(objInvoke);
                    if (obj instanceof List) {
                        arrayList.addAll((List) obj);
                    }
                }
            }
            while (true) {
                if (i >= arrayList.size()) {
                    z = false;
                    break;
                }
                Object obj2 = arrayList.get(i);
                if ((obj2 instanceof Number) && Math.abs(((Number) obj2).floatValue() - EXTRA_SPEED) < 0.001f) {
                    break;
                }
                i++;
            }
        } catch (Throwable th) {
        }
        i = 0;
        if (!z) {
            arrayList.add(Float.valueOf(EXTRA_SPEED));
            Collections.sort(arrayList, CMP);
        }
        if (arrayList.size() < 2) {
            arrayList.clear();
            int i2 = 0;
            while (true) {
                float[] fArr = SMART_WITH_175;
                if (i2 >= fArr.length) {
                    break;
                }
                arrayList.add(Float.valueOf(fArr[i2]));
                i2++;
            }
        }
        ArrayList arrayList2 = new ArrayList();
        for (int i3 = 0; i3 < arrayList.size(); i3++) {
            Object obj3 = arrayList.get(i3);
            if (obj3 instanceof Number) {
                Object objNewItem = newItem(classLoader, ((Number) obj3).floatValue());
                if (objNewItem != null) {
                    obj3 = objNewItem;
                }
                arrayList2.add(obj3);
            } else {
                arrayList2.add(obj3);
            }
        }
        return arrayList2;
    }

    private static void ensure175OnPanelH(Object obj, ClassLoader classLoader) {
        boolean z;
        if (obj == null) {
            return;
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField("s");
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            ArrayList arrayList = new ArrayList();
            if (obj2 instanceof List) {
                arrayList.addAll((List) obj2);
            }
            for (int i = 0; i < arrayList.size(); i++) {
                Float fItemValue = itemValue(arrayList.get(i));
                if (fItemValue != null && Math.abs(fItemValue.floatValue() - EXTRA_SPEED) < 0.001f) {
                    int i2 = log175;
                    log175 = i2 + 1;
                    if (i2 < 4) {
                        log("面板 $h 已含 1.75x（" + arrayList.size() + " 档）");
                        return;
                    }
                    return;
                }
            }
            if (!arrayList.isEmpty() && (arrayList.get(0) instanceof Number)) {
                z = true;
            } else {
                z = false;
            }
            Object objValueOf = z ? Float.valueOf(EXTRA_SPEED) : newItem(classLoader, EXTRA_SPEED);
            if (objValueOf == null) {
                return;
            }
            arrayList.add(objValueOf);
            Collections.sort(arrayList, ITEM_CMP);
            if (setField(obj, declaredField, arrayList)) {
                int i3 = log175;
                log175 = i3 + 1;
                if (i3 < 4) {
                    log("面板 $h 已补 1.75x → " + arrayList.size() + " 档");
                }
                qlog("面板档位行已补 1.75x → " + arrayList.size() + " 档");
                try {
                    Field declaredField2 = obj.getClass().getDeclaredField("r");
                    Field declaredField3 = obj.getClass().getDeclaredField("t");
                    declaredField2.setAccessible(true);
                    declaredField3.setAccessible(true);
                    Object obj3 = declaredField2.get(obj);
                    Object obj4 = declaredField3.get(obj);
                    if (obj3 != null && obj4 != null) {
                        for (Method method : obj3.getClass().getMethods()) {
                            if (method.getName().equals("setAdapter") && method.getParameterTypes().length == 1) {
                                method.setAccessible(true);
                                method.invoke(obj3, obj4);
                                return;
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        } catch (Throwable th2) {
            int i4 = log175;
            log175 = i4 + 1;
            if (i4 < 6) {
                log("面板 $h 补 1.75x 失败：" + th2);
            }
        }
    }

    
    public static Float itemValue(Object obj) {
        if (obj instanceof Number) {
            return Float.valueOf(((Number) obj).floatValue());
        }
        if (obj == null) {
            return null;
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField("b");
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            if (obj2 instanceof Number) {
                return Float.valueOf(((Number) obj2).floatValue());
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static Object newItem(ClassLoader classLoader, float f) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, ITEM_CLS);
            if (clsLoadClass == null) {
                int i = log175;
                log175 = i + 1;
                if (i < 6) {
                    log("没找到倍速列表项类 com.dragon.read.component.shortvideo.impl.moredialog.x2");
                }
                return null;
            }
            Constructor<?> declaredConstructor = clsLoadClass.getDeclaredConstructor(String.class, Float.TYPE);
            declaredConstructor.setAccessible(true);
            return declaredConstructor.newInstance(fmt(f), Float.valueOf(f));
        } catch (Throwable th) {
            int i2 = log175;
            log175 = i2 + 1;
            if (i2 < 6) {
                log("造倍速项失败：" + th);
            }
            return null;
        }
    }

    private static void pullAndFix(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, dyn("speed.opt", OPT_COMPANION));
            if (clsLoadClass == null) {
                return;
            }
            Method declaredMethod = clsLoadClass.getDeclaredMethod("a", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            if (objInvoke == null) {
                int i = log175;
                log175 = i + 1;
                if (i < 3) {
                    log("主动补档：a() 返回 null（配置还没就绪）");
                    return;
                }
                return;
            }
            ensure175On(objInvoke);
        } catch (Throwable th) {
            int i2 = log175;
            log175 = i2 + 1;
            if (i2 < 5) {
                log("主动补档失败：" + th);
            }
        }
    }

    private static void ensure175On(Object obj) {
        if (obj == null) {
            int i = log175;
            log175 = i + 1;
            if (i < 3) {
                log("补档跳过：配置对象为 null");
                return;
            }
            return;
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField("playrateList");
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            ArrayList arrayList = new ArrayList();
            if (obj2 instanceof List) {
                arrayList.addAll((List) obj2);
            }
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
                Object obj3 = arrayList.get(i2);
                if ((obj3 instanceof Number) && Math.abs(((Number) obj3).floatValue() - EXTRA_SPEED) < 0.001f) {
                    int i3 = log175;
                    log175 = i3 + 1;
                    if (i3 < 2) {
                        log("倍速列表已含 1.75x（" + arrayList.size() + " 档），不用补");
                        return;
                    }
                    return;
                }
            }
            arrayList.add(Float.valueOf(EXTRA_SPEED));
            Collections.sort(arrayList, CMP);
            if (setField(obj, declaredField, arrayList)) {
                int i4 = log175;
                log175 = i4 + 1;
                if (i4 < 4) {
                    log("倍速列表已补 1.75x → " + arrayList.size() + " 档：" + arrayList);
                }
            }
        } catch (Throwable th) {
            int i5 = log175;
            log175 = i5 + 1;
            if (i5 < 5) {
                log("补 1.75x 失败：" + th);
            }
        }
    }

    private static boolean setField(Object obj, Field field, Object obj2) {
        try {
            field.set(obj, obj2);
            return true;
        } catch (Throwable th) {
            try {
                Field declaredField = Field.class.getDeclaredField("modifiers");
                declaredField.setAccessible(true);
                declaredField.setInt(field, field.getModifiers() & (-17));
                field.set(obj, obj2);
                return true;
            } catch (Throwable th2) {
                int i = log175;
                log175 = i + 1;
                if (i < 5) {
                    log("写字段 " + field.getName() + " 失败：" + th2);
                    return false;
                }
                return false;
            }
        }
    }

    private static void installSpeedFix(final ClassLoader classLoader) {
        hookControllerM1(classLoader);
        try {
            String strDyn = dyn("speed.layout", SPEED_LAYOUT);
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, strDyn);
            if (clsLoadClass == null) {
                log("没找到倍速显示控件（动态定位也没命中）：" + strDyn);
            } else {
                log("已挂：倍速显示控件 U0 x" + HookKit.hookAllByName(clsLoadClass, "U0", new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda9
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        PlaySpeed.lambda$installSpeedFix$8(classLoader, chain);
                    }
                }) + "（" + strDyn + "），固定值 " + fmt(fixedSpeed()));
            }
        } catch (Throwable th) {
            log("倍速显示控件挂载失败：" + th);
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, ENGINE_CLS);
            if (clsLoadClass2 != null) {
                log("已挂：引擎兜底 m5.b setSpeed x" + HookKit.hookAllByName(clsLoadClass2, "setSpeed", new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda10
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        PlaySpeed.lambda$installSpeedFix$9(chain);
                    }
                }));
            }
        } catch (Throwable th2) {
            log("引擎兜底挂载失败：" + th2);
        }
        try {
            Class<?> clsLoadClass3 = HookKit.loadClass(classLoader, ACT_SERIES);
            if (clsLoadClass3 != null) {
                HookKit.hookAfter(clsLoadClass3, "onResume", new HookKit.After() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda11
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        PlaySpeed.lambda$installSpeedFix$11(classLoader, obj, obj2, list);
                    }
                });
                log("已挂：进播放页时主动恢复记忆/锁定倍数");
            }
        } catch (Throwable th3) {
            log("主动设置挂载失败：" + th3);
        }
    }

    static /* synthetic */ void lambda$installSpeedFix$8(ClassLoader classLoader, HookKit.Chain chain) {
        List<Object> listArgs = chain.args();
        if (listArgs == null || listArgs.size() != 1 || !(listArgs.get(0) instanceof Number)) {
            return;
        }
        float fFloatValue = ((Number) listArgs.get(0)).floatValue();
        sCur = fFloatValue;
        if ((flags() & 2) == 0) {
            return;
        }
        float fFixedSpeed = fixedSpeed();
        if (Math.abs(fFloatValue - fFixedSpeed) < 0.001f) {
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis();
        if (jUptimeMillis - sLastFix < FIX_COOLDOWN_MS) {
            return;
        }
        sLastFix = jUptimeMillis;
        if (logFix < 300) {
            log("倍速变成 " + fmt(fFloatValue) + " → 拉回固定值 " + fmt(fFixedSpeed));
            logFix++;
        }
        applyFixedNow(classLoader);
    }

    static /* synthetic */ void lambda$installSpeedFix$9(HookKit.Chain chain) {
        if ((flags() & 2) == 0) {
            return;
        }
        chain.setArg(0, Float.valueOf(fixedSpeed()));
    }

    static /* synthetic */ void lambda$installSpeedFix$11(final ClassLoader classLoader, Object obj, Object obj2, List list) {
        if ((flags() & 4) != 0) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            boolean z = jUptimeMillis - sMemAtPlay > 3000;
            sMemAtPlay = jUptimeMillis;
            armMemRestore(z);
        }
        boostFixLoop();
        long[] jArr = {600, 1200, 2400, 4800};
        for (int i = 0; i < 4; i++) {
            try {
                H.postDelayed(new Runnable() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        PlaySpeed.lambda$installSpeedFix$10(classLoader);
                    }
                }, jArr[i]);
            } catch (Throwable th) {
            }
        }
    }

    static /* synthetic */ void lambda$installSpeedFix$10(ClassLoader classLoader) {
        if ((flags() & 4) != 0) {
            applyMemRestore(classLoader);
        }
        if ((flags() & 2) != 0) {
            applyFixedNow(classLoader);
        }
    }

    private static boolean isHostAutoSource(List<Object> list) {
        if (list != null) {
            try {
                if (list.size() >= 2 && list.get(1) != null) {
                    String simpleName = list.get(1).getClass().getSimpleName();
                    String[] strArr = {"PLAYER_INTERNAL", "PLAYER_RESTORE", "SPEED_LOCK", "CLEAR_SCREEN_BAR"};
                    for (int i = 0; i < 4; i++) {
                        if (strArr[i].equals(simpleName)) {
                            return true;
                        }
                    }
                    return false;
                }
            } catch (Throwable th) {
            }
        }
        return false;
    }

    
    public static void hookControllerM1(ClassLoader classLoader) {
        if (sM1Hooked) {
            return;
        }
        try {
            Object objFindController = sCtrl != null ? sCtrl : findController(classLoader);
            if (objFindController == null) {
                return;
            }
            sCtrl = objFindController;
            Class<?> cls = objFindController.getClass();
            int iHookAllByName = HookKit.hookAllByName(cls, "m1", new HookKit.Before() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda12
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    PlaySpeed.lambda$hookControllerM1$12(chain);
                }
            });
            sM1Hooked = iHookAllByName > 0;
            log("已挂：倍速控制器 " + cls.getName() + "#m1 x" + iHookAllByName + "（固定倍数按监听）");
            qlog("已挂：倍速控制器 m1 x" + iHookAllByName + "（固定倍数=监听式）");
        } catch (Throwable th) {
            log("拦截控制器 m1 失败：" + th);
        }
    }

    static /* synthetic */ void lambda$hookControllerM1$12(HookKit.Chain chain) {
        List<Object> listArgs = chain.args();
        if (listArgs == null || listArgs.isEmpty() || !(listArgs.get(0) instanceof Number)) {
            return;
        }
        float fFloatValue = ((Number) listArgs.get(0)).floatValue();
        if ((flags() & 4) != 0 && !isHostAutoSource(listArgs) && fFloatValue > 0.0f && Math.abs(fFloatValue - 1.0f) > 0.001f) {
            memRemember(fFloatValue);
        }
        if ((flags() & 2) == 0) {
            return;
        }
        float fFixedSpeed = fixedSpeed();
        if (Math.abs(fFloatValue - fFixedSpeed) < 0.001f) {
            return;
        }
        chain.setArg(0, Float.valueOf(fFixedSpeed));
        if (logFix < 300) {
            log("拦截改倍速 " + fmt(fFloatValue) + " → 固定值 " + fmt(fFixedSpeed) + "（监听式）");
            logFix++;
        }
    }

    private static void boostFixLoop() {
        sFixQuiet = 0;
    }

    private static void startFixLoop(final ClassLoader classLoader) {
        if (sLoopStarted) {
            return;
        }
        sLoopStarted = true;
        final Handler handler = new Handler(Looper.getMainLooper());
        armMemRestore(true);
        handler.postDelayed(new Runnable() { // from class: com.hgdj.mod.PlaySpeed.4
            
            @Override // java.lang.Runnable
            public void run() {
                boolean z;
                try {
                    if ((PlaySpeed.flags() & 4) != 0) {
                        PlaySpeed.applyMemRestore(classLoader);
                    }
                    if ((PlaySpeed.flags() & 6) != 0 && !PlaySpeed.sM1Hooked) {
                        PlaySpeed.hookControllerM1(classLoader);
                    }
                    if ((PlaySpeed.flags() & 2) == 0) {
                        z = false;
                    } else {
                        Object objFindController = PlaySpeed.sCtrl;
                        if (objFindController == null) {
                            objFindController = PlaySpeed.findController(classLoader);
                        }
                        if (objFindController != null) {
                            Object unused = PlaySpeed.sCtrl = objFindController;
                        }
                        float f = PlaySpeed.sCur;
                        float curSpeed = PlaySpeed.readCurSpeed(classLoader, objFindController);
                        if (curSpeed > 0.0f) {
                            f = curSpeed;
                        }
                        float fFixedSpeed = PlaySpeed.fixedSpeed();
                        if (f <= 0.0f || Math.abs(f - fFixedSpeed) <= 0.001f) {
                            z = false;
                        } else {
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            if (jUptimeMillis - PlaySpeed.sLastFix >= PlaySpeed.FIX_COOLDOWN_MS) {
                                long unused2 = PlaySpeed.sLastFix = jUptimeMillis;
                                if (PlaySpeed.logFix < 300) {
                                    PlaySpeed.log("纠偏：当前 " + PlaySpeed.fmt(f) + " ≠ 固定值 " + PlaySpeed.fmt(fFixedSpeed) + " → 重设");
                                    PlaySpeed.access$1008();
                                }
                                PlaySpeed.applyFixedNow(classLoader);
                            }
                            z = true;
                        }
                    }
                    if (z) {
                        int unused3 = PlaySpeed.sFixQuiet = 0;
                    } else if (PlaySpeed.sFixQuiet <= 3) {
                        PlaySpeed.access$1308();
                    }
                } catch (Throwable th) {
                }
                try {
                    handler.postDelayed(this, PlaySpeed.sFixQuiet > 3 ? 3000L : PlaySpeed.FIX_INTERVAL_MS);
                } catch (Throwable th2) {
                }
            }
        }, FIX_INTERVAL_MS);
        log("已启动：倍速纠偏循环（热 1000ms / 空闲 3000ms 自适应）");
    }

    
    public static void applyFixedNow(ClassLoader classLoader) {
        try {
            applyFixedValue(classLoader, fixedSpeed());
        } catch (Throwable th) {
            if (logFix < 300) {
                log("主动设置失败：" + th);
            }
        }
    }

    
    public static void applyMemRestore(ClassLoader classLoader) {
        try {
            if ((flags() & 4) == 0) {
                return;
            }
            float fMemSpeed = memSpeed();
            if (fMemSpeed > 0.0f && sMemRestoreLeft > 0) {
                Object objFindController = sCtrl != null ? sCtrl : findController(classLoader);
                if (objFindController == null) {
                    return;
                }
                sCtrl = objFindController;
                float curSpeed = readCurSpeed(classLoader, objFindController);
                if (curSpeed > 0.0f && Math.abs(curSpeed - fMemSpeed) < 0.001f) {
                    sMemRestoreLeft = 0;
                    return;
                }
                sMemRestoreLeft--;
                if (!sMemToastShown) {
                    sMemToastShown = true;
                    toastOnRestore(fMemSpeed, "恢复记忆倍速：" + fmt(fMemSpeed));
                    if (sMemLogCount < 2) {
                        sMemLogCount++;
                        RemoveFeedVideoAds.coreLog(NAME, "记忆补速：" + (curSpeed > 0.0f ? "当前 " + fmt(curSpeed) : "（读不到）") + " → " + fmt(fMemSpeed) + "（剩 " + sMemRestoreLeft + " 次）");
                    }
                } else {
                    memToastLog("本轮已弹过 → 静默（目标 " + fmt(fMemSpeed) + "，当前 " + (curSpeed > 0.0f ? fmt(curSpeed) : "（读不到）") + "）");
                }
                applyFixedValue(classLoader, fMemSpeed);
            }
        } catch (Throwable th) {
        }
    }

    private static void applyFixedValue(ClassLoader classLoader, float f) {
        try {
            if ((flags() & 2) == 0 && (flags() & 4) == 0) {
                return;
            }
            Object objFindController = sCtrl;
            if (objFindController == null) {
                objFindController = findController(classLoader);
            }
            if (objFindController == null) {
                if (logFix < 300) {
                    log("主动设置：还拿不到倍速控制器");
                    return;
                }
                return;
            }
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, SOURCE_CLS);
            Object objEnumOf = enumOf(clsLoadClass, "PLAYER_INTERNAL");
            if (objEnumOf == null) {
                objEnumOf = enumOf(clsLoadClass, "PREFERENCE_SYNC");
            }
            for (Method method : objFindController.getClass().getMethods()) {
                if (method.getName().equals("m1")) {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 2 && parameterTypes[0] == Float.TYPE) {
                        method.setAccessible(true);
                        method.invoke(objFindController, Float.valueOf(f), objEnumOf);
                        if (logFix < 300) {
                            log("主动设置倍速 " + fmt(f) + "（源=" + objEnumOf + "）");
                        }
                        logFix++;
                        return;
                    }
                }
            }
            if (logFix < 300) {
                log("主动设置：没找到可调用的 m1");
            }
        } catch (Throwable th) {
            if (logFix < 300) {
                log("主动设置失败：" + th);
            }
        }
    }

    
    public static float readCurSpeed(ClassLoader classLoader, Object obj) {
        if (obj == null) {
            return -1.0f;
        }
        try {
            Method method = sReadSpeedM;
            if (method == null) {
                Class<?> clsLoadClass = HookKit.loadClass(classLoader, speedUtil());
                if (clsLoadClass == null) {
                    return -1.0f;
                }
                for (Method method2 : HookKit.declaredMethods(clsLoadClass)) {
                    if (method2.getName().equals("b") && method2.getParameterTypes().length == 1 && method2.getReturnType() == Float.TYPE) {
                        method2.setAccessible(true);
                        sReadSpeedM = method2;
                        method = method2;
                        break;
                    }
                }
                if (method == null) {
                    return -1.0f;
                }
            }
            Object objInvoke = method.invoke(null, obj);
            if (objInvoke instanceof Number) {
                return ((Number) objInvoke).floatValue();
            }
        } catch (Throwable th) {
        }
        return -1.0f;
    }

    
    public static Object findController(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, speedCtrlCompanion());
            if (clsLoadClass == null) {
                if (logFix < 300) {
                    log("没找到倍速控制 Companion " + speedCtrlCompanion());
                }
                return null;
            }
            Method declaredMethod = clsLoadClass.getDeclaredMethod("a", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            if (objInvoke != null) {
                if (logFix < 300) {
                    log("拿到倍速控制器 " + objInvoke.getClass().getName());
                }
                return objInvoke;
            }
            return null;
        } catch (Throwable th) {
            if (logFix < 300) {
                log("取倍速控制器失败：" + th);
            }
        }
    }

    private static Object enumOf(Class<?> cls, String str) {
        if (cls == null || !cls.isEnum()) {
            return null;
        }
        try {
            return Enum.valueOf(cls, str);
        } catch (Throwable th) {
            try {
                Object[] enumConstants = cls.getEnumConstants();
                if (enumConstants != null && enumConstants.length > 0) {
                    return enumConstants[enumConstants.length - 1];
                }
            } catch (Throwable th2) {
            }
            return null;
        }
    }

    static float fixedSpeed() {
        float f = sFixed;
        if (f > 0.0f) {
            return f;
        }
        float f2 = 1.5f;
        try {
            Map<String, String> all = ConfigIO.readAll();
            String str = all == null ? null : all.get(Config.KEY_SPEED_FIX_VALUE);
            if (str != null && str.trim().length() > 0) {
                f2 = Float.parseFloat(str.trim());
            }
        } catch (Throwable th) {
        }
        if (f2 < 0.5f) {
            f2 = 0.5f;
        }
        if (f2 > 3.0f) {
            f2 = 3.0f;
        }
        sFixed = f2;
        return f2;
    }

    static void resetCache() {
        sFixed = -1.0f;
        sFlag = -1;
    }

    static boolean memEnabled() {
        return (flags() & 4) != 0;
    }

    private static float memPrefSpeed(ClassLoader classLoader) {
        try {
            Object objFindController = sCtrl != null ? sCtrl : findController(classLoader);
            if (objFindController == null) {
                return -1.0f;
            }
            sCtrl = objFindController;
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, speedUtil());
            if (clsLoadClass == null) {
                return -1.0f;
            }
            for (Method method : HookKit.declaredMethods(clsLoadClass)) {
                if (method.getName().equals("a") && method.getParameterTypes().length == 1 && method.getReturnType() == Float.TYPE) {
                    method.setAccessible(true);
                    Object objInvoke = method.invoke(null, objFindController);
                    if (objInvoke instanceof Number) {
                        return ((Number) objInvoke).floatValue();
                    }
                }
            }
        } catch (Throwable th) {
        }
        return -1.0f;
    }

    private static void rememberFromHostChange(ClassLoader classLoader) {
    }

    static float memSpeed() {
        float f;
        try {
            Map<String, String> all = ConfigIO.readAll();
            String str = all == null ? null : all.get(KEY_SPEED_MEM_VAL);
            f = (str == null || str.trim().length() <= 0) ? -1.0f : Float.parseFloat(str.trim());
        } catch (Throwable th) {
            f = -1.0f;
        }
        if (f < 0.5f || f > 3.0f) {
            return -1.0f;
        }
        return f;
    }

    static void memRemember(float f) {
        if (f < 0.5f || f > 3.0f) {
            return;
        }
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(KEY_SPEED_MEM_VAL, String.valueOf(f));
            ConfigIO.writeAll(all);
            toastOnSpeedChange(f, "已记忆当前倍速：" + fmt(f));
            sMemAtPlay = 0L;
            sMemToastShown = false;
            if (sMemLogCount < 4) {
                sMemLogCount++;
                RemoveFeedVideoAds.coreLog(NAME, "记忆已写=" + fmt(f));
            }
        } catch (Throwable th) {
            log("写记忆倍速失败 " + th);
        }
    }

    private static boolean toastEnabled() {
        try {
            return ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_SPEED_TOAST, Config.def(Config.KEY_SPEED_TOAST));
        } catch (Throwable th) {
            return true;
        }
    }

    private static void toastOnSpeedChange(float f, String str) {
        if (f < 0.5f || f > 3.0f) {
            return;
        }
        synchronized (TOAST_LOCK) {
            if (Math.abs(f - sLastToastSpeed) < 0.001f) {
                return;
            }
            sLastToastSpeed = f;
            toast(str);
        }
    }

    private static void toastOnRestore(float f, String str) {
        if (f < 0.5f || f > 3.0f) {
            return;
        }
        synchronized (TOAST_LOCK) {
            float f2 = sLastRestoreToastSpeed;
            if (Math.abs(f - f2) < 0.001f) {
                memToastLog("恢复提示：同值（" + fmt(f) + " = 上次 " + fmt(f2) + "）→ 静默");
                return;
            }
            sLastRestoreToastSpeed = f;
            memToastLog("恢复提示：值变了（" + fmt(f2) + " → " + fmt(f) + "）→ 弹一条");
            toast(str);
        }
    }

    private static void toast(final String str) {
        try {
            if (toastEnabled()) {
                synchronized (TOAST_LOCK) {
                    long jUptimeMillis = SystemClock.uptimeMillis();
                    long j = sLastToastAt;
                    if (j == 0 || jUptimeMillis - j >= 3000) {
                        sLastToastMsg = str;
                        sLastToastAt = jUptimeMillis;
                        final Context context = sCurAct != null ? sCurAct : sAppCtx;
                        if (context == null) {
                            sAppCtx = mainAppContext();
                            context = sAppCtx;
                        }
                        if (context == null) {
                            return;
                        }
                        H.post(new Runnable() { // from class: com.hgdj.mod.PlaySpeed.5
                            @Override // java.lang.Runnable
                            public void run() {
                                try {
                                    Toast toastMakeText = Toast.makeText(context, str, 0);
                                    toastMakeText.setGravity(48, 0, 0);
                                    toastMakeText.show();
                                } catch (Throwable th) {
                                }
                            }
                        });
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    static boolean fixEnabled() {
        return (flags() & 2) != 0;
    }

    static void setMemEnabled(boolean z) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_SPEED_MEM, String.valueOf(z));
            ConfigIO.writeAll(all);
            if (z) {
                setFixEnabled(false);
            }
            sFlag = -1;
        } catch (Throwable th) {
            log("写记忆倍速开关失败 " + th);
        }
    }

    static String fmt(float f) {
        return Math.abs(f - ((float) Math.round(f))) < 0.001f ? Math.round(f) + "x" : f + "x";
    }

    static String fixLabel() {
        return fmt(fixedSpeed()) + (fixEnabled() ? Config.SPONSOR_CODE : "（未开启）");
    }

    static void setFixEnabled(boolean z) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_SPEED_FIX, String.valueOf(z));
            ConfigIO.writeAll(all);
            if (z) {
                setMemEnabled(false);
            }
            sFlag = -1;
        } catch (Throwable th) {
            log("写固定倍数开关失败 " + th);
        }
    }

    static void setFixValue(float f) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_SPEED_FIX_VALUE, String.valueOf(f));
            ConfigIO.writeAll(all);
            resetCache();
        } catch (Throwable th) {
            log("写固定倍数失败 " + th);
        }
    }

    static boolean extra175Enabled() {
        return (flags() & 1) != 0;
    }

    static void setExtra175(boolean z) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_SPEED_175, String.valueOf(z));
            ConfigIO.writeAll(all);
            sFlag = -1;
        } catch (Throwable th) {
            log("写 1.75x 开关失败 " + th);
        }
    }

    private static void refreshMutualSwitch(Switch r1) {
        if (r1 != null) {
            try {
                r1.setChecked(false);
            } catch (Throwable th) {
            }
        }
    }

    static void showFixPicker(Activity activity, Runnable runnable) {
        showFixPicker(activity, runnable, false);
    }

    static void showFixPicker(final Activity activity, final Runnable runnable, final boolean z) {
        if (activity != null) {
            sCurAct = activity;
        }
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        try {
            fixedSpeed();
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 12.0f));
            linearLayout.addView(Ui.header(activity, "播放倍速", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f));
            LinearLayout linearLayout3 = new LinearLayout(activity);
            linearLayout3.setOrientation(1);
            linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout3.addView(Ui.text(activity, "倍速面板补 1.75x", 15.5f, -15658732));
            TextView textViewText = Ui.text(activity, "红果倍速面板里加上 1.75x 档位（服务端下发的列表里没有它）", 12.5f, -7434605);
            textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout3.addView(textViewText);
            linearLayout2.addView(linearLayout3);
            Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
            iosSwitch.setChecked(extra175Enabled());
            iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda14
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    PlaySpeed.lambda$showFixPicker$13(activity, compoundButton, z2);
                }
            });
            linearLayout2.addView(iosSwitch);
            linearLayoutMacCard.addView(linearLayout2);
            linearLayoutMacCard.addView(Ui.macHair(activity));
            final Ui.IosSwitch iosSwitch2 = Ui.iosSwitch(activity);
            final Ui.IosSwitch iosSwitch3 = Ui.iosSwitch(activity);
            LinearLayout linearLayout4 = new LinearLayout(activity);
            linearLayout4.setOrientation(0);
            linearLayout4.setGravity(16);
            linearLayout4.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f));
            LinearLayout linearLayout5 = new LinearLayout(activity);
            linearLayout5.setOrientation(1);
            linearLayout5.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout5.addView(Ui.text(activity, "锁定播放倍数", 15.5f, -15658732));
            TextView textViewText2 = Ui.text(activity, "锁定与记忆二选一；锁死为下面的值，手动切换也会被拉回", 12.5f, -7434605);
            textViewText2.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout5.addView(textViewText2);
            linearLayout4.addView(linearLayout5);
            iosSwitch2.setChecked(fixEnabled());
            iosSwitch2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda15
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    PlaySpeed.lambda$showFixPicker$14(iosSwitch3, activity, compoundButton, z2);
                }
            });
            linearLayout4.addView(iosSwitch2);
            linearLayoutMacCard.addView(linearLayout4);
            LinearLayout linearLayout6 = new LinearLayout(activity);
            linearLayout6.setOrientation(0);
            linearLayout6.setGravity(16);
            linearLayout6.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 8.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 8.0f));
            LinearLayout linearLayout7 = new LinearLayout(activity);
            linearLayout7.setOrientation(1);
            linearLayout7.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout7.addView(Ui.text(activity, "设置倍数", 15.5f, -15658732));
            TextView textViewText3 = Ui.text(activity, "当前 " + fmt(fixedSpeed()) + "\u3000点此选择", 12.5f, -16745729);
            textViewText3.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout7.addView(textViewText3);
            linearLayout6.addView(linearLayout7);
            linearLayout6.addView(Ui.text(activity, "›", 19.0f, -7434605));
            Ui.clickDeep(linearLayout6, new View.OnClickListener() { // from class: com.hgdj.mod.PlaySpeed.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    PlaySpeed.showFixSpeedChooser(activity, z);
                }
            });
            linearLayoutMacCard.addView(linearLayout6);
            linearLayoutMacCard.addView(Ui.macHair(activity));
            LinearLayout linearLayout8 = new LinearLayout(activity);
            linearLayout8.setOrientation(0);
            linearLayout8.setGravity(16);
            linearLayout8.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f));
            LinearLayout linearLayout9 = new LinearLayout(activity);
            linearLayout9.setOrientation(1);
            linearLayout9.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout9.addView(Ui.text(activity, "记忆播放倍数", 15.5f, -15658732));
            TextView textViewText4 = Ui.text(activity, "把实际用的倍速记下来，重启不丢（起播/切集被拉回 默认 会自动恢复）", 12.5f, -7434605);
            textViewText4.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout9.addView(textViewText4);
            linearLayout8.addView(linearLayout9);
            iosSwitch3.setChecked(memEnabled());
            iosSwitch3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda16
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    PlaySpeed.lambda$showFixPicker$15(iosSwitch2, activity, compoundButton, z2);
                }
            });
            linearLayout8.addView(iosSwitch3);
            linearLayoutMacCard.addView(linearLayout8);
            linearLayoutMacCard.addView(Ui.macHair(activity));
            LinearLayout linearLayout10 = new LinearLayout(activity);
            linearLayout10.setOrientation(0);
            linearLayout10.setGravity(16);
            linearLayout10.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 9.0f));
            LinearLayout linearLayout11 = new LinearLayout(activity);
            linearLayout11.setOrientation(1);
            linearLayout11.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout11.addView(Ui.text(activity, "倍速操作提示", 15.5f, -15658732));
            TextView textViewText5 = Ui.text(activity, "切换倍速时顶部提示「已记忆 / 恢复记忆」，可关闭", 12.5f, -7434605);
            textViewText5.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout11.addView(textViewText5);
            linearLayout10.addView(linearLayout11);
            Ui.IosSwitch iosSwitch4 = Ui.iosSwitch(activity);
            iosSwitch4.setChecked(toastEnabled());
            iosSwitch4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda17
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                    PlaySpeed.lambda$showFixPicker$16(activity, compoundButton, z2);
                }
            });
            linearLayout10.addView(iosSwitch4);
            linearLayoutMacCard.addView(linearLayout10);
            linearLayout.addView(linearLayoutMacCard);
            TextView textViewText6 = Ui.text(activity, "只在短剧播放页生效；改完立即生效，不用重启红果。", 12.5f, -7434605);
            textViewText6.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
            linearLayout.addView(textViewText6);
            LinearLayout linearLayout12 = new LinearLayout(activity);
            linearLayout12.setOrientation(0);
            linearLayout12.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
            TextView textViewMacBtn = Ui.macBtn(activity, "完成", true);
            textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda18
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    PlaySpeed.lambda$showFixPicker$17(alertDialogArr, runnable, view);
                }
            });
            linearLayout12.addView(textViewMacBtn);
            linearLayout.addView(linearLayout12);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            alertDialogArr[0] = alertDialogCreate;
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
        } catch (Throwable th) {
            log("播放倍速窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showFixPicker$13(Activity activity, CompoundButton compoundButton, boolean z) {
        setExtra175(z);
        Toast.makeText(activity, z ? "已开启 1.75x" : "已取消 1.75x", 0).show();
    }

    static /* synthetic */ void lambda$showFixPicker$14(Switch r0, Activity activity, CompoundButton compoundButton, boolean z) {
        setFixEnabled(z);
        if (z) {
            setMemEnabled(false);
            refreshMutualSwitch(r0);
        }
        Toast.makeText(activity, z ? "锁定倍数已开启（记忆已关）" : "锁定倍数已关闭", 0).show();
    }

    static /* synthetic */ void lambda$showFixPicker$15(Switch r0, Activity activity, CompoundButton compoundButton, boolean z) {
        setMemEnabled(z);
        if (z) {
            setFixEnabled(false);
            refreshMutualSwitch(r0);
        }
        Toast.makeText(activity, z ? "记忆倍数已开启（锁定已关）" : "记忆倍数已关闭", 0).show();
    }

    static /* synthetic */ void lambda$showFixPicker$16(Activity activity, CompoundButton compoundButton, boolean z) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_SPEED_TOAST, String.valueOf(z));
            ConfigIO.writeAll(all);
            Toast.makeText(activity, z ? "倍速操作提示已开启" : "倍速操作提示已关闭", 0).show();
        } catch (Throwable th) {
            log("写提示开关失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showFixPicker$17(AlertDialog[] alertDialogArr, Runnable runnable, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        if (runnable != null) {
            runnable.run();
        }
    }

    
    public static void showFixSpeedChooser(final Activity activity, boolean z) {
        try {
            float fFixedSpeed = fixedSpeed();
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 12.0f));
            linearLayout.addView(Ui.header(activity, "选择倍数", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            int i = 0;
            while (true) {
                float[] fArr = FIX_OPTS;
                if (i < fArr.length) {
                    final float f = fArr[i];
                    LinearLayout linearLayout2 = new LinearLayout(activity);
                    linearLayout2.setOrientation(0);
                    linearLayout2.setGravity(16);
                    linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f));
                    float f2 = f - fFixedSpeed;
                    TextView textViewText = Ui.text(activity, fmt(f), 15.5f, Math.abs(f2) < 0.001f ? -16745729 : -15658732);
                    textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                    linearLayout2.addView(textViewText);
                    if (Math.abs(f2) < 0.001f) {
                        linearLayout2.addView(Ui.text(activity, "✓ 当前", 12.5f, -16745729));
                    }
                    Ui.clickDeep(linearLayout2, new View.OnClickListener() { // from class: com.hgdj.mod.PlaySpeed$$ExternalSyntheticLambda13
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            PlaySpeed.lambda$showFixSpeedChooser$18(f, activity, alertDialogArr, view);
                        }
                    });
                    linearLayoutMacCard.addView(linearLayout2);
                    if (i != fArr.length - 1) {
                        linearLayoutMacCard.addView(Ui.macHair(activity));
                    }
                    i++;
                } else {
                    linearLayout.addView(linearLayoutMacCard);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
                    alertDialogArr[0] = alertDialogCreate;
                    Ui.darkDialog(alertDialogCreate, activity);
                    alertDialogCreate.show();
                    return;
                }
            }
        } catch (Throwable th) {
            log("选择倍数二级窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showFixSpeedChooser$18(float f, Activity activity, AlertDialog[] alertDialogArr, View view) {
        setFixValue(f);
        Toast.makeText(activity, "倍数已设为 " + fmt(f), 0).show();
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }
}
