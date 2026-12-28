package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;


public final class ForceMaxQuality {
    private static final long CORRECT_INTERVAL_IDLE_MS = 6000;
    private static final long CORRECT_INTERVAL_MS = 3000;
    private static final int CORRECT_MAX_FAIL = 2;
    private static final int ENGINE_MAX = 8;
    private static final String ENGINE_PKG = "com.ss.ttvideoengine.";
    private static final long ENUM_DELAY_MS = 3500;
    private static final String HOST_ENTRY_CLS = "e65.w";
    private static final int IDLE_AFTER = 4;
    public static final String NAME = "ForceMaxQuality";
    private static final String RES_CLS = "com.ss.ttvideoengine.Resolution";
    private static final long RETRY_BACKOFF_MS = 60000;
    private static volatile String sBestName;
    private static volatile Object sBestVal;
    private static volatile int sCorrectCount;
    private static volatile Method sGetBefore;
    private static volatile Method sGetCur;
    private static volatile Object sLastEngine;
    private static volatile boolean sLoopRunning;
    private static volatile int sQuietRounds;
    private static volatile Class<?> sResCls;
    private static volatile Method sSetRes;
    private static final String[] PREFER = {"ExtremelyHigh", "SuperHigh", "High", "Auto"};
    private static final String[] DESC_CHAIN = {"ExtremelyHigh", "SuperHigh", "H_High", "High", "Standard"};
    private static final String ENGINE_TYPE = "com.ss.ttvideoengine.TTVideoEngine";
    private static final String[] FALLBACK_CLASSES = {"com.ss.ttvideoengine.TTVideoEngineImpl", ENGINE_TYPE};
    private static final Map<Object, Boolean> sEngines = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<Object, Long> sRetryAt = Collections.synchronizedMap(new WeakHashMap());
    private static final Map<Object, Integer> sFail = Collections.synchronizedMap(new WeakHashMap());
    private static final Set<Object> sBackoffLogged = Collections.newSetFromMap(new WeakHashMap());
    static final String[][] QUALITY_OPTS = {new String[]{"1080P（最高）", "ExtremelyHigh"}, new String[]{"720P", "SuperHigh"}, new String[]{"540P", "H_High"}, new String[]{"480P", "High"}, new String[]{"360P", "Standard"}, new String[]{"自动", "Auto"}};

    static /* synthetic */ int access$1408() {
        int i = sQuietRounds;
        sQuietRounds = i + 1;
        return i;
    }

    static /* synthetic */ int access$808() {
        int i = sCorrectCount;
        sCorrectCount = i + 1;
        return i;
    }

    private ForceMaxQuality() {
    }

    public static void install(ClassLoader classLoader) {
        installWithRetry(classLoader, 1);
    }

    
    public static void installWithRetry(final ClassLoader classLoader, final int i) {
        boolean zDoInstall;
        try {
            zDoInstall = doInstall(classLoader);
        } catch (Throwable th) {
            HookKit.log("ForceMaxQuality: 安装异常 " + th);
            zDoInstall = false;
        }
        if (!zDoInstall && i <= 6) {
            HookKit.log("ForceMaxQuality: 第 " + i + " 次没准备好，1.5 秒后重试");
            try {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hgdj.mod.ForceMaxQuality.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ForceMaxQuality.installWithRetry(classLoader, i + 1);
                    }
                }, 1500L);
            } catch (Throwable th2) {
            }
        }
    }

    private static boolean doInstall(final ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, RES_CLS);
            if (clsLoadClass == null) {
                HookKit.log("ForceMaxQuality: 未找到 com.ss.ttvideoengine.Resolution，跳过");
                return false;
            }
            sResCls = clsLoadClass;
            Object objPickBest = pickBest(clsLoadClass);
            if (objPickBest == null) {
                return false;
            }
            sBestVal = objPickBest;
            int iHookInstanceCollect = hookInstanceCollect(classLoader, false);
            if (iHookInstanceCollect == 0) {
                try {
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hgdj.mod.ForceMaxQuality.2
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                HookKit.log("ForceMaxQuality: 延迟枚举补钩 x" + ForceMaxQuality.hookInstanceCollect(classLoader, true));
                            } catch (Throwable th) {
                            }
                        }
                    }, ENUM_DELAY_MS);
                } catch (Throwable th) {
                }
            }
            int iHookEntryCollect = hookEntryCollect(classLoader);
            boolean zStartCorrectLoop = startCorrectLoop(classLoader, clsLoadClass, objPickBest);
            String str = "已启动";
            RemoveFeedVideoAds.coreQuiet(NAME, "目标档位=" + sBestName + " 引擎hook=" + iHookInstanceCollect + " 入口收集=" + iHookEntryCollect + " 纠偏循环=" + (zStartCorrectLoop ? "已启动" : "未启动"));
            StringBuilder sbAppend = new StringBuilder().append("ForceMaxQuality: 目标档位=").append(sBestName).append(" 引擎hook=").append(iHookInstanceCollect).append(" 入口收集=").append(iHookEntryCollect).append(" 纠偏循环=");
            if (!zStartCorrectLoop) {
                str = "未启动";
            }
            HookKit.log(sbAppend.append(str).toString());
            return zStartCorrectLoop;
        } catch (Throwable th2) {
            HookKit.log("ForceMaxQuality: 安装失败 " + th2);
            return false;
        }
    }

    
    public static int hookInstanceCollect(ClassLoader classLoader, boolean z) {
        Class<?> clsLoadClass;
        boolean z2;
        LinkedHashSet<Class> linkedHashSet = new LinkedHashSet();
        for (String str : FALLBACK_CLASSES) {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, str);
            if (clsLoadClass2 != null) {
                linkedHashSet.add(clsLoadClass2);
            }
        }
        if (z) {
            try {
                for (String str2 : ClassScanner.classNames(classLoader)) {
                    if (str2 != null && str2.indexOf(36) < 0 && str2.startsWith(ENGINE_PKG) && (clsLoadClass = HookKit.loadClass(classLoader, str2)) != null) {
                        linkedHashSet.add(clsLoadClass);
                    }
                }
            } catch (Throwable th) {
            }
        }
        int iHookAllByName = 0;
        for (Class cls : linkedHashSet) {
            for (Method method : safeMethods(cls)) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                int length = parameterTypes.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        z2 = false;
                        break;
                    }
                    if (parameterTypes[i] == sResCls) {
                        z2 = true;
                        break;
                    }
                    i++;
                }
                if (z2) {
                    iHookAllByName += HookKit.hookAllByName(cls, method.getName(), new HookKit.Before() { // from class: com.hgdj.mod.ForceMaxQuality$$ExternalSyntheticLambda4
                        @Override // com.hgdj.mod.HookKit.Before
                        public final void call(HookKit.Chain chain) {
                            ForceMaxQuality.rememberEngine(chain.thisObject());
                        }
                    });
                }
            }
        }
        return iHookAllByName;
    }

    
    public static void rememberEngine(Object obj) {
        if (obj == null || obj == sLastEngine) {
            return;
        }
        Map<Object, Boolean> map = sEngines;
        if (map.size() >= ENGINE_MAX) {
            sLastEngine = obj;
            return;
        }
        try {
            map.put(obj, Boolean.TRUE);
            sLastEngine = obj;
        } catch (Throwable th) {
        }
    }

    private static int hookEntryCollect(ClassLoader classLoader) {
        boolean z;
        int i = 0;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, pickResolved("maxq.entry", HOST_ENTRY_CLS));
            if (clsLoadClass == null) {
                return 0;
            }
            int iHookAllByName = 0;
            for (Method method : safeMethods(clsLoadClass)) {
                try {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    int length = parameterTypes.length;
                    int i2 = 0;
                    while (true) {
                        if (i2 >= length) {
                            z = false;
                            break;
                        }
                        if (parameterTypes[i2] == sResCls) {
                            z = true;
                            break;
                        }
                        i2++;
                    }
                    if (z) {
                        iHookAllByName += HookKit.hookAllByName(clsLoadClass, method.getName(), new HookKit.Before() { // from class: com.hgdj.mod.ForceMaxQuality$$ExternalSyntheticLambda3
                            @Override // com.hgdj.mod.HookKit.Before
                            public final void call(HookKit.Chain chain) {
                                ForceMaxQuality.collectEngineFromWrapper(chain.thisObject());
                            }
                        });
                    }
                } catch (Throwable th) {
                    i = iHookAllByName;
                }
            }
            return iHookAllByName;
        } catch (Throwable th2) {
        }
        return i;
    }

    
    public static void collectEngineFromWrapper(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            Class<?> superclass = obj.getClass();
            int i = 0;
            while (superclass != null) {
                int i2 = i + 1;
                if (i < 6) {
                    for (Field field : superclass.getDeclaredFields()) {
                        String name = field.getType().getName();
                        if (ENGINE_TYPE.equals(name) || name.contains("TTVideoEngineImpl")) {
                            field.setAccessible(true);
                            Object obj2 = field.get(obj);
                            if (obj2 != null) {
                                rememberEngine(obj2);
                            }
                        }
                    }
                    superclass = superclass.getSuperclass();
                    i = i2;
                } else {
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean startCorrectLoop(ClassLoader classLoader, Class<?> cls, final Object obj) {
        String next;
        if (sLoopRunning) {
            return true;
        }
        Class<?> clsPickEngineImpl = null;
        for (String str : FALLBACK_CLASSES) {
            clsPickEngineImpl = pickEngineImpl(classLoader, str, cls);
            if (clsPickEngineImpl != null) {
                break;
            }
        }
        if (clsPickEngineImpl == null) {
            try {
                Iterator<String> it = ClassScanner.classNames(classLoader).iterator();
                while (it.hasNext() && ((next = it.next()) == null || !next.startsWith(ENGINE_PKG) || (clsPickEngineImpl = pickEngineImpl(classLoader, next, cls)) == null)) {
                }
            } catch (Throwable th) {
            }
        }
        if (clsPickEngineImpl == null) {
            HookKit.log("ForceMaxQuality: 没找到同时有 getCurrentResolution/configResolution 的引擎类，纠偏不可用");
            return false;
        }
        try {
            sGetCur.setAccessible(true);
            sSetRes.setAccessible(true);
        } catch (Throwable th2) {
        }
        try {
            RemoveFeedVideoAds.coreQuiet(NAME, "已挂：监听 " + clsPickEngineImpl.getName() + "#configResolution x" + HookKit.hookAllByName(clsPickEngineImpl, "configResolution", new HookKit.Before() { // from class: com.hgdj.mod.ForceMaxQuality$$ExternalSyntheticLambda0
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    ForceMaxQuality.lambda$startCorrectLoop$2(chain);
                }
            }) + "（改画质当场替换成目标档）");
        } catch (Throwable th3) {
            RemoveFeedVideoAds.coreLog(NAME, "监听 configResolution 挂载失败：" + th3);
        }
        sLoopRunning = true;
        HookKit.log("ForceMaxQuality: 纠偏循环启动（" + clsPickEngineImpl.getName() + "，热 " + CORRECT_INTERVAL_MS + "ms / 空闲 " + CORRECT_INTERVAL_IDLE_MS + "ms 自适应）");
        final Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() { // from class: com.hgdj.mod.ForceMaxQuality.3
            @Override // java.lang.Runnable
            public void run() {
                boolean z;
                Object[] array;
                try {
                    array = ForceMaxQuality.sEngines.keySet().toArray();
                } catch (Throwable th4) {
                    try {
                        array = new Object[0];
                    } catch (Throwable th5) {
                        z = false;
                    }
                }
                z = false;
                for (Object obj2 : array) {
                    try {
                        if (obj2 != null && !ForceMaxQuality.isGaveUp(obj2)) {
                            try {
                                Object objInvoke = ForceMaxQuality.sGetCur.invoke(obj2, new Object[0]);
                                Object obj3 = obj;
                                if (ForceMaxQuality.sameRes(objInvoke, obj3)) {
                                    ForceMaxQuality.clearFail(obj2);
                                } else {
                                    z = true;
                                    ForceMaxQuality.sSetRes.invoke(obj2, obj3);
                                    Object objInvoke2 = ForceMaxQuality.sGetCur.invoke(obj2, new Object[0]);
                                    if (ForceMaxQuality.sameRes(objInvoke2, obj3)) {
                                        ForceMaxQuality.clearFail(obj2);
                                        if (ForceMaxQuality.access$808() < 5) {
                                            HookKit.log("ForceMaxQuality: 纠偏成功 " + objInvoke + " -> " + ForceMaxQuality.nameOf(obj3));
                                        }
                                    } else {
                                        int iBumpFail = ForceMaxQuality.bumpFail(obj2);
                                        if (iBumpFail >= 2) {
                                            if (ForceMaxQuality.engineDowngraded(obj2) && ForceMaxQuality.access$808() < 5) {
                                                HookKit.log("ForceMaxQuality: 引擎自己降档（带宽，当前 " + objInvoke2 + "）→ 目标档仍是 " + ForceMaxQuality.nameOf(obj3));
                                            }
                                            ForceMaxQuality.sRetryAt.put(obj2, Long.valueOf(System.currentTimeMillis() + ForceMaxQuality.RETRY_BACKOFF_MS));
                                            if (ForceMaxQuality.sBackoffLogged.add(obj2)) {
                                                RemoveFeedVideoAds.coreLog(ForceMaxQuality.NAME, "这条线路暂时定不到 " + ForceMaxQuality.nameOf(obj3) + "（当前 " + objInvoke2 + "）→ 安静 60 秒再试（同类只记一次）");
                                            }
                                        } else if (ForceMaxQuality.access$808() < 5) {
                                            HookKit.log("ForceMaxQuality: 档位还没生效（" + objInvoke2 + "，第 " + iBumpFail + " 次）→ 再等一轮");
                                        }
                                    }
                                }
                            } catch (Throwable th6) {
                            }
                        }
                    } catch (Throwable th7) {
                    }
                }
                if (z) {
                    int unused = ForceMaxQuality.sQuietRounds = 0;
                } else if (ForceMaxQuality.sQuietRounds <= 4) {
                    ForceMaxQuality.access$1408();
                }
                handler.postDelayed(this, ForceMaxQuality.sQuietRounds > 4 ? ForceMaxQuality.CORRECT_INTERVAL_IDLE_MS : ForceMaxQuality.CORRECT_INTERVAL_MS);
            }
        }, CORRECT_INTERVAL_MS);
        return true;
    }

    static /* synthetic */ void lambda$startCorrectLoop$2(HookKit.Chain chain) {
        List<Object> listArgs;
        Object obj = sBestVal;
        if (obj == null || (listArgs = chain.args()) == null || listArgs.isEmpty() || sameRes(listArgs.get(0), obj)) {
            return;
        }
        chain.setArg(0, obj);
        int i = sCorrectCount;
        sCorrectCount = i + 1;
        if (i < 5) {
            HookKit.log("ForceMaxQuality: 拦截改画质 " + nameOf(listArgs.get(0)) + " → " + nameOf(obj));
        }
    }

    
    public static String nameOf(Object obj) {
        if (obj == null) {
            return Config.SPONSOR_CODE;
        }
        for (String str : DESC_CHAIN) {
            try {
                Field field = obj.getClass().getField(str);
                field.setAccessible(true);
                if (field.get(null) == obj) {
                    return str;
                }
            } catch (Throwable th) {
            }
        }
        return String.valueOf(obj);
    }

    
    public static boolean sameRes(Object obj, Object obj2) {
        if (obj == null || obj2 == null) {
            return obj == obj2;
        }
        if (obj == obj2) {
            return true;
        }
        try {
            if (obj.equals(obj2)) {
                return true;
            }
        } catch (Throwable th) {
        }
        try {
            return String.valueOf(obj).equals(String.valueOf(obj2));
        } catch (Throwable th2) {
            return false;
        }
    }

    
    public static boolean isGaveUp(Object obj) {
        try {
            Map<Object, Long> map = sRetryAt;
            Long l = map.get(obj);
            if (l == null) {
                return false;
            }
            if (System.currentTimeMillis() >= l.longValue()) {
                map.remove(obj);
                clearFail(obj);
                return false;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    
    public static boolean engineDowngraded(Object obj) {
        Object objInvoke;
        try {
            if (sGetBefore != null && (objInvoke = sGetBefore.invoke(obj, new Object[0])) != null) {
                return !sameRes(objInvoke, sGetCur.invoke(obj, new Object[0]));
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    
    public static int bumpFail(Object obj) {
        try {
            Map<Object, Integer> map = sFail;
            Integer num = map.get(obj);
            int iIntValue = (num == null ? 0 : num.intValue()) + 1;
            map.put(obj, Integer.valueOf(iIntValue));
            return iIntValue;
        } catch (Throwable th) {
            return 2;
        }
    }

    
    public static void clearFail(Object obj) {
        try {
            sFail.remove(obj);
        } catch (Throwable th) {
        }
    }

    private static Class<?> pickEngineImpl(ClassLoader classLoader, String str, Class<?> cls) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
            if (clsLoadClass != null && !clsLoadClass.isInterface()) {
                Method method = clsLoadClass.getMethod("getCurrentResolution", new Class[0]);
                Method method2 = clsLoadClass.getMethod("configResolution", cls);
                if (method != null && method2 != null) {
                    sGetCur = method;
                    sSetRes = method2;
                    try {
                        sGetBefore = clsLoadClass.getMethod("getResolutionBeforeDowngrade", new Class[0]);
                    } catch (Throwable th) {
                        sGetBefore = null;
                    }
                    return clsLoadClass;
                }
                return null;
            }
            return null;
        } catch (Throwable th2) {
        }
    }

    private static void HookLogOff() {
        HookKit.log("ForceMaxQuality: 画质档位 = 关闭，不干预清晰度");
    }

    static String qualityName() {
        try {
            Map<String, String> all = ConfigIO.readAll();
            String str = all == null ? null : all.get(Config.KEY_QUALITY);
            return (str == null || str.trim().length() <= 0) ? "ExtremelyHigh" : str.trim();
        } catch (Throwable th) {
            return "ExtremelyHigh";
        }
    }

    static String qualityLabel() {
        String strQualityName = qualityName();
        int i = 0;
        while (true) {
            String[][] strArr = QUALITY_OPTS;
            if (i < strArr.length) {
                if (strArr[i][1].equals(strQualityName)) {
                    return strArr[i][0];
                }
                i++;
            } else {
                return strQualityName;
            }
        }
    }

    static void setQuality(String str) {
        try {
            Map all = ConfigIO.readAll();
            if (all == null) {
                all = new LinkedHashMap();
            }
            all.put(Config.KEY_QUALITY, str);
            ConfigIO.writeAll(all);
        } catch (Throwable th) {
            HookKit.log("ForceMaxQuality: 写画质档位失败 " + th);
        }
    }

    private static LinearLayout masterSwitchRow(final Activity activity) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        boolean z = true;
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, "强制指定画质", 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, "关掉 = 不干预清晰度（选「自动」= 让引擎自己选）。改完重启红果生效。", 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        try {
            z = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_MAX_QUALITY, Config.def(Config.KEY_MAX_QUALITY));
        } catch (Throwable th) {
        }
        iosSwitch.setChecked(z);
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.ForceMaxQuality.4
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                try {
                    ConfigIO.put(Config.KEY_MAX_QUALITY, z2);
                    Toast.makeText(activity, (z2 ? "已开启" : "已关闭") + " 强制指定画质 · 重启红果生效", 0).show();
                } catch (Throwable th2) {
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    static void showPicker(Activity activity, Runnable runnable) {
        showPicker(activity, runnable, false);
    }

    static void showPicker(final Activity activity, Runnable runnable, boolean z) {
        char c = 1;
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        try {
            String strQualityName = qualityName();
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 12.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 12.0f));
            int i = 0;
            linearLayout.addView(Ui.header(activity, "强制指定画质", false, z));
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            linearLayoutMacCard.addView(masterSwitchRow(activity));
            linearLayoutMacCard.addView(Ui.macHair(activity));
            int i2 = 0;
            while (true) {
                String[][] strArr = QUALITY_OPTS;
                if (i2 < strArr.length) {
                    String[] strArr2 = strArr[i2];
                    final String str = strArr2[i];
                    final String str2 = strArr2[c];
                    LinearLayout linearLayout2 = new LinearLayout(activity);
                    linearLayout2.setOrientation(i);
                    linearLayout2.setGravity(16);
                    linearLayout2.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f), Ui.dp(activity, 4.0f), Ui.dp(activity, 11.0f));
                    TextView textViewText = Ui.text(activity, str, 15.5f, str2.equals(strQualityName) ? -16745729 : -15658732);
                    textViewText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                    linearLayout2.addView(textViewText);
                    if (str2.equals(strQualityName)) {
                        linearLayout2.addView(Ui.text(activity, "✓ 当前", 12.5f, -16745729));
                    }
                    Ui.clickDeep(linearLayout2, new View.OnClickListener() { // from class: com.hgdj.mod.ForceMaxQuality$$ExternalSyntheticLambda1
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            ForceMaxQuality.lambda$showPicker$3(str2, activity, str, alertDialogArr, view);
                        }
                    });
                    linearLayoutMacCard.addView(linearLayout2);
                    if (i2 != strArr.length - 1) {
                        linearLayoutMacCard.addView(Ui.macHair(activity));
                    }
                    i2++;
                    c = 1;
                    i = 0;
                } else {
                    linearLayout.addView(linearLayoutMacCard);
                    TextView textViewText2 = Ui.text(activity, "「强制指定画质」开关打开时生效；改完要「强行停止红果」再打开。", 12.5f, -7434605);
                    textViewText2.setPadding(0, Ui.dp(activity, 8.0f), 0, 0);
                    linearLayout.addView(textViewText2);
                    LinearLayout linearLayout3 = new LinearLayout(activity);
                    linearLayout3.setOrientation(0);
                    linearLayout3.setPadding(0, Ui.dp(activity, 12.0f), 0, 0);
                    TextView textViewMacBtn = Ui.macBtn(activity, "取消", false);
                    textViewMacBtn.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                    textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.ForceMaxQuality$$ExternalSyntheticLambda2
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            ForceMaxQuality.lambda$showPicker$4(alertDialogArr, view);
                        }
                    });
                    linearLayout3.addView(textViewMacBtn);
                    linearLayout.addView(linearLayout3);
                    AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
                    alertDialogArr[0] = alertDialogCreate;
                    Ui.darkDialog(alertDialogCreate, activity);
                    alertDialogCreate.show();
                    return;
                }
            }
        } catch (Throwable th) {
            HookKit.log("ForceMaxQuality: 画质档位窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showPicker$3(String str, Activity activity, String str2, AlertDialog[] alertDialogArr, View view) {
        setQuality(str);
        Toast.makeText(activity, "画质已设为 " + str2 + " · 强行停止红果后重新打开生效", 1).show();
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    static /* synthetic */ void lambda$showPicker$4(AlertDialog[] alertDialogArr, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    private static Object pickBest(Class<?> cls) {
        String strQualityName = qualityName();
        if ("OFF".equals(strQualityName)) {
            sBestName = "OFF";
            HookLogOff();
            return null;
        }
        try {
            Field field = cls.getField(strQualityName);
            field.setAccessible(true);
            Object obj = field.get(null);
            if (obj != null) {
                sBestName = strQualityName;
                HookKit.log("ForceMaxQuality: 使用指定档位 " + strQualityName);
                return obj;
            }
        } catch (Throwable th) {
            HookKit.log("ForceMaxQuality: 指定档位 " + strQualityName + " 不存在，回退默认");
        }
        for (String str : PREFER) {
            try {
                Field field2 = cls.getField(str);
                field2.setAccessible(true);
                Object obj2 = field2.get(null);
                if (obj2 != null) {
                    sBestName = str;
                    return obj2;
                }
                continue;
            } catch (Throwable th2) {
            }
        }
        ArrayList arrayList = new ArrayList();
        try {
            for (Field field3 : cls.getFields()) {
                if (field3.getType() == cls) {
                    arrayList.add(field3.getName());
                    String lowerCase = field3.getName().toLowerCase();
                    if (lowerCase.contains("extremelyhigh") || lowerCase.contains("1080") || lowerCase.contains("superhigh")) {
                        field3.setAccessible(true);
                        Object obj3 = field3.get(null);
                        if (obj3 != null) {
                            sBestName = field3.getName();
                            HookKit.log("ForceMaxQuality: 档位改用模糊匹配 " + sBestName);
                            return obj3;
                        }
                    }
                }
            }
        } catch (Throwable th3) {
        }
        HookKit.log("ForceMaxQuality: Resolution 可用档位 = " + arrayList + "，都不匹配 " + Arrays.toString(PREFER));
        return null;
    }

    private static List<Method> safeMethods(Class<?> cls) {
        try {
            ArrayList arrayList = new ArrayList();
            for (Method method : HookKit.declaredMethods(cls)) {
                arrayList.add(method);
            }
            return arrayList;
        } catch (Throwable th) {
            return new ArrayList();
        }
    }

    private static String pickResolved(String str, String str2) {
        try {
            String str3 = ClassScanner.get(str);
            return (str3 == null || str3.isEmpty() || "-".equals(str3)) ? str2 : str3;
        } catch (Throwable th) {
        }
    }
}
