package com.hgdj.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;


public final class HideCustom {
    private static final int ACCENT = -16087809;
    private static final int ACCENT_DIM = 856327423;
    private static final int CUSTOM_TAG = 2112883391;
    private static final int DOT_GREEN = -14104512;
    private static final int DOT_RED = -41129;
    private static final int DOT_YELLOW = -82898;
    private static final int MAC_BG = -1088676834;
    private static final int MAC_CARD = -1087624146;
    private static final int MAC_GREEN = -13577896;
    private static final int MAC_RED = -47814;
    private static final int MAC_SEP = 654311423;
    private static final int MAC_SUB = -6381913;
    private static final int MAX_NODES = 1500;
    private static final int MAX_ROWS = 120;
    private static final int MIN_SIZE_DP = 12;
    public static final String NAME = "HideCustom";
    private static final String NAME_PREFIX = "hn:";
    private static final int OVERLAY_TAG = 2112883392;
    private static final long REHIDE_MIN_MS = 600;
    private static final long SWEEP_MIN_MS = 2000;
    private static final int SWEEP_NODES = 1500;
    private static View decor;
    private static volatile boolean hasSlotFlag;
    private static volatile boolean hasTreeFlag;
    private static volatile boolean hasZoneFlag;
    private static volatile int hiddenCount;
    private static long lastRehide;
    private static long lastSweep;
    private static boolean pickDownOutside;
    private static volatile boolean picking;
    private static Activity previewAct;
    private static View previewBox;
    private static volatile boolean previewKeep;
    private static volatile boolean previewOn;
    private static View previewPanel;
    private static View previewRoot;
    private static View previewTarget;
    private static float pvDragX;
    private static float pvDragY;
    private static TextView pvInfo;
    private static LinearLayout pvListHost;
    private static TextView pvPick;
    private static ScrollView pvScroll;
    private static TextView pvState;
    private static TextView pvTitle;
    private static TextView pvToggle;
    private static volatile boolean restoring;
    private static volatile int sHideLog;
    private static volatile long sMasterAt;
    private static volatile Activity top;
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final ViewTreeObserver.OnGlobalLayoutListener GL = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda3
        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public final void onGlobalLayout() {
            HideCustom.onLayoutChanged();
        }
    };
    private static volatile Set<String> keys = new LinkedHashSet();
    private static volatile boolean sMasterOn = true;
    private static final WeakHashMap<View, String> KEY_CACHE = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> HIDDEN = new WeakHashMap<>();
    private static final Set<String> sLoggedHide = new HashSet();
    private static final HashSet<String> NAMED = new HashSet<>();
    private static List<View> previewList = new ArrayList();
    private static final int MAC_TEXT = -1;
    private static int previewIdx = MAC_TEXT;

    static boolean masterOn() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - sMasterAt < 1000) {
            return sMasterOn;
        }
        boolean z = true;
        try {
            Map<String, String> all = ConfigIO.readAll();
            if (all != null && !ConfigIO.getBoolean(all, Config.KEY_PENDANT, Config.def(Config.KEY_PENDANT))) {
                z = false;
            }
        } catch (Throwable th) {
        }
        boolean z2 = sMasterOn;
        sMasterOn = z;
        sMasterAt = jCurrentTimeMillis;
        if (z2 && !z) {
            try {
                H.post(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda19
                    @Override // java.lang.Runnable
                    public final void run() {
                        HideCustom.restoreAll();
                    }
                });
            } catch (Throwable th2) {
            }
            try {
                H.post(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda20
                    @Override // java.lang.Runnable
                    public final void run() {
                        HidePendant.restoreAll();
                    }
                });
            } catch (Throwable th3) {
            }
            try {
                reloadKeys();
            } catch (Throwable th4) {
            }
        }
        return z;
    }

    private HideCustom() {
    }

    public static void install(ClassLoader classLoader) {
        try {
            reloadKeys();
            if (!masterOn()) {
                Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.app.Activity");
                if (clsLoadClass != null) {
                    HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda14
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            HideCustom.lambda$install$0(obj, obj2, list);
                        }
                    });
                }
                HookKit.log(4, "HideCustom: 总开关已关 → 只装恢复逻辑，不挂 View 钩子");
                RemoveFeedVideoAds.coreLog(NAME, "已装：总开关=false → 不挂任何 View 钩子（只保留进页面恢复）");
                return;
            }
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "android.app.Activity");
            if (clsLoadClass2 != null) {
                HookKit.hookAfter(clsLoadClass2, "onResume", new HookKit.After() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda15
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        HideCustom.lambda$install$1(obj, obj2, list);
                    }
                });
                HookKit.hookAfter(clsLoadClass2, "onPause", new HookKit.After() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda16
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        HideCustom.lambda$install$2(obj, obj2, list);
                    }
                });
                HookKit.hookBefore(clsLoadClass2, "dispatchTouchEvent", new HookKit.Before() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda17
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HideCustom.onTouchPreview(chain);
                    }
                });
            }
            if (!masterOn()) {
                RemoveFeedVideoAds.coreQuiet(NAME, "已装：总开关=false → 不挂任何 View 钩子（只保留进页面恢复）");
                return;
            }
            installGate(classLoader);
            HookKit.log(4, "HideCustom: 已装，自定义隐藏 " + keys.size() + " 项");
            RemoveFeedVideoAds.coreQuiet(NAME, "已装：总开关=" + masterOn() + " 生效规则 " + keys.size() + " 项");
        } catch (Throwable th) {
            HookKit.log(4, "HideCustom: 安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$install$0(Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            enter((Activity) obj);
        }
    }

    static /* synthetic */ void lambda$install$1(Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            enter((Activity) obj);
        }
    }

    static /* synthetic */ void lambda$install$2(Object obj, Object obj2, List list) {
        if (obj == top) {
            detach();
        }
        if (obj == previewAct && (obj instanceof Activity) && ((Activity) obj).isFinishing()) {
            previewAct = null;
            H.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda18
                @Override // java.lang.Runnable
                public final void run() {
                    HideCustom.closePreviewIfOrphan();
                }
            }, 1500L);
        }
    }

    private static void enter(Activity activity) {
        top = activity;
        adoptPreview(activity);
        attach(activity);
        if (!masterOn()) {
            keys = new LinkedHashSet();
        }
        restoreStale();
        sweepNow();
        try {
            Handler handler = H;
            handler.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    HideCustom.sweepNow();
                }
            }, 800L);
            handler.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    HideCustom.sweepNow();
                }
            }, SWEEP_MIN_MS);
        } catch (Throwable th) {
        }
    }

    private static void attach(Activity activity) {
        try {
            View decorView = activity.getWindow().getDecorView();
            if (decorView == decor) {
                return;
            }
            detach();
            decor = decorView;
        } catch (Throwable th) {
        }
    }

    private static void detach() {
        ViewTreeObserver viewTreeObserver;
        try {
            View view = decor;
            if (view != null && (viewTreeObserver = view.getViewTreeObserver()) != null && viewTreeObserver.isAlive()) {
                viewTreeObserver.removeOnGlobalLayoutListener(GL);
            }
        } catch (Throwable th) {
        }
        decor = null;
    }

    
    public static void onLayoutChanged() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastRehide >= REHIDE_MIN_MS) {
            lastRehide = jCurrentTimeMillis;
            rehide();
        }
        if (jCurrentTimeMillis - lastSweep < SWEEP_MIN_MS) {
            return;
        }
        lastSweep = jCurrentTimeMillis;
        sweepNow();
    }

    private static void rehide() {
        Activity activity;
        try {
            if ((keys.isEmpty() && keepKeysSnapshot().isEmpty()) || (activity = top) == null) {
                return;
            }
            rehideIn(activity.getWindow().getDecorView(), 0, new int[]{0});
        } catch (Throwable th) {
        }
    }

    private static void rehideIn(View view, int i, int[] iArr) {
        if (view == null || i > 40) {
            return;
        }
        try {
            int i2 = iArr[0];
            if (i2 > 400) {
                return;
            }
            iArr[0] = i2 + 1;
            if (isHiddenByUs(view)) {
                if (!matches(view)) {
                    unhideNow(view);
                } else if (view.getVisibility() != 8) {
                    view.setVisibility(8);
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i3 = 0; i3 < viewGroup.getChildCount(); i3++) {
                    rehideIn(viewGroup.getChildAt(i3), i + 1, iArr);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static Set<String> keepKeysSnapshot() {
        try {
            return loadKeys(Config.KEY_CLEAN_KEEP);
        } catch (Throwable th) {
            return keys;
        }
    }

    
    public static void sweepNow() {
        try {
            Activity activity = top;
            if (activity == null) {
                return;
            }
            if (keys.isEmpty() && HIDDEN.isEmpty()) {
                return;
            }
            sweep(activity, activity.getWindow().getDecorView(), 0, new int[]{0});
        } catch (Throwable th) {
        }
    }

    private static void installGate(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.view.View");
            if (clsLoadClass == null) {
                return;
            }
            HookKit.hookBefore(clsLoadClass, "setVisibility", new HookKit.Before() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda27
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HideCustom.lambda$installGate$3(chain);
                }
            });
            HookKit.hookAfter(clsLoadClass, "onAttachedToWindow", new HookKit.After() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda28
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    HideCustom.lambda$installGate$4(obj, obj2, list);
                }
            });
            HookKit.log(4, "HideCustom: 补隐藏闸门已装（出现即隐藏，无轮询）");
        } catch (Throwable th) {
            HookKit.log(4, "HideCustom: 补隐藏闸门安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$installGate$3(HookKit.Chain chain) {
        try {
            if (restoring) {
                return;
            }
            if (keys.isEmpty() && hiddenCount == 0) {
                return;
            }
            List<Object> listArgs = chain.args();
            Object obj = (listArgs == null || listArgs.isEmpty()) ? null : listArgs.get(0);
            if ((obj instanceof Integer) && ((Integer) obj).intValue() == 0) {
                Object objThisObject = chain.thisObject();
                if (objThisObject instanceof View) {
                    View view = (View) objThisObject;
                    boolean zIsHiddenByUs = isHiddenByUs(view);
                    if (!keys.isEmpty() || zIsHiddenByUs) {
                        if (matches(view)) {
                            hideNow(view);
                            chain.skip();
                        } else if (zIsHiddenByUs) {
                            unmarkHidden(view);
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$installGate$4(Object obj, Object obj2, List list) {
        try {
            if (obj instanceof View) {
                if (keys.isEmpty() && hiddenCount == 0) {
                    return;
                }
                View view = (View) obj;
                if (keys.isEmpty()) {
                    if (isHiddenByUs(view)) {
                        unmarkHidden(view);
                    }
                } else {
                    if (!matches(view)) {
                        if (isHiddenByUs(view)) {
                            unmarkHidden(view);
                            return;
                        }
                        return;
                    }
                    hideNow(view);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean matches(View view) {
        return matchedKey(view, true) != null;
    }

    private static String matchedKey(View view, boolean z) {
        Activity activity;
        String strStructKey;
        try {
            if (keys.isEmpty()) {
                return null;
            }
            String strCachedKey = cachedKey(view);
            if (strCachedKey != null && keys.contains(strCachedKey)) {
                return strCachedKey;
            }
            if (hasTreeRule() && (strStructKey = structKey(view)) != null && keys.contains(strStructKey)) {
                return strStructKey;
            }
            if ((hasZoneRule() || hasSlotRule()) && ((!z || (view.getWidth() > 0 && view.getHeight() > 0 && mostlyOnScreen(view))) && (activity = top) != null)) {
                String strZoneOf = zoneOf(activity, view);
                if (keys.contains("zone:" + strZoneOf)) {
                    return "zone:" + strZoneOf;
                }
                String strSlotKey = slotKey(strZoneOf, view);
                if (strSlotKey != null && keys.contains(strSlotKey)) {
                    return strSlotKey;
                }
            }
            return null;
        } catch (Throwable th) {
        }
    }

    private static boolean hasTreeRule() {
        return hasTreeFlag;
    }

    private static void refreshRuleFlags() {
        boolean z;
        boolean z2;
        boolean z3 = false;
        try {
            z = false;
            z2 = false;
            for (String str : keys) {
                try {
                    if (str != null) {
                        if (str.startsWith("zone:")) {
                            z3 = true;
                        } else if (str.startsWith("slot:")) {
                            z = true;
                        } else if (str.startsWith("tree:")) {
                            z2 = true;
                        }
                    }
                } catch (Throwable th) {
                }
            }
        } catch (Throwable th2) {
            z = false;
            z2 = false;
        }
        hasZoneFlag = z3;
        hasSlotFlag = z;
        hasTreeFlag = z2;
    }

    private static boolean isHiddenByUs(View view) {
        boolean zContainsKey;
        try {
            if (view.getTag(CUSTOM_TAG) != null) {
                return true;
            }
            if (hiddenCount == 0) {
                return false;
            }
            WeakHashMap<View, Boolean> weakHashMap = HIDDEN;
            synchronized (weakHashMap) {
                zContainsKey = weakHashMap.containsKey(view);
            }
            return zContainsKey;
        } catch (Throwable th) {
            return false;
        }
    }

    
    
    
    private static void markHidden(android.view.View r2) {
        /*
            java.lang.Boolean r0 = java.lang.Boolean.TRUE     // Catch: java.lang.Throwable -> L9
            r1 = 2112883391(0x7df00abf, float:3.9883814E37)
            r2.setTag(r1, r0)     // Catch: java.lang.Throwable -> L9
            goto La
        L9:
            r0 = move-exception
        La:
            java.util.WeakHashMap<android.view.View, java.lang.Boolean> r0 = com.hgdj.mod.HideCustom.HIDDEN     // Catch: java.lang.Throwable -> L1d
            monitor-enter(r0)     // Catch: java.lang.Throwable -> L1d
            java.lang.Boolean r1 = java.lang.Boolean.TRUE     // Catch: java.lang.Throwable -> L1a
            r0.put(r2, r1)     // Catch: java.lang.Throwable -> L1a
            int r2 = r0.size()     // Catch: java.lang.Throwable -> L1a
            com.hgdj.mod.HideCustom.hiddenCount = r2     // Catch: java.lang.Throwable -> L1a
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L1a
            goto L1e
        L1a:
            r2 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L1a
            throw r2     // Catch: java.lang.Throwable -> L1d
        L1d:
            r2 = move-exception
        L1e:
            return
        */
        throw new UnsupportedOperationException("Method unavailable: com.hgdj.mod.HideCustom.markHidden(android.view.View):void");
    }

    
    
    
    private static void unmarkHidden(android.view.View r2) {
        /*
            r0 = 2112883391(0x7df00abf, float:3.9883814E37)
            r1 = 0
            r2.setTag(r0, r1)     // Catch: java.lang.Throwable -> L8
            goto L9
        L8:
            r0 = move-exception
        L9:
            java.util.WeakHashMap<android.view.View, java.lang.Boolean> r0 = com.hgdj.mod.HideCustom.HIDDEN     // Catch: java.lang.Throwable -> L1a
            monitor-enter(r0)     // Catch: java.lang.Throwable -> L1a
            r0.remove(r2)     // Catch: java.lang.Throwable -> L17
            int r2 = r0.size()     // Catch: java.lang.Throwable -> L17
            com.hgdj.mod.HideCustom.hiddenCount = r2     // Catch: java.lang.Throwable -> L17
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L17
            goto L1b
        L17:
            r2 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L17
            throw r2     // Catch: java.lang.Throwable -> L1a
        L1a:
            r2 = move-exception
        L1b:
            return
        */
        throw new UnsupportedOperationException("Method unavailable: com.hgdj.mod.HideCustom.unmarkHidden(android.view.View):void");
    }

    
    public static void hideNow(View view) {
        String strMatchedKey;
        markHidden(view);
        try {
            view.setVisibility(8);
        } catch (Throwable th) {
        }
        if (sHideLog < 20) {
            try {
                strMatchedKey = matchedKey(view, true);
            } catch (Throwable th2) {
                strMatchedKey = null;
            }
            String str = view.getClass().getName() + " ← " + strMatchedKey;
            if (sLoggedHide.add(str)) {
                sHideLog++;
                RemoveFeedVideoAds.coreLog(NAME, "藏起来 " + str + "（总开关=" + masterOn() + "）");
            }
        }
    }

    
    public static void unhideNow(View view) {
        unmarkHidden(view);
        try {
            view.setVisibility(0);
        } catch (Throwable th) {
        }
    }

    
    
    
    static void restoreStale() {
        int i;
        boolean z;
        try {
            ArrayList arrayList = new ArrayList();
            WeakHashMap<View, Boolean> weakHashMap = HIDDEN;
            synchronized (weakHashMap) {
                Iterator<View> it = weakHashMap.keySet().iterator();
                while (true) {
                    boolean zMatches = false;
                    if (!it.hasNext()) {
                        break;
                    }
                    View next = it.next();
                    if (next != null) {
                        try {
                            z = next.getParent() != null;
                        } catch (Throwable th) {
                            z = false;
                        }
                        if (z) {
                            try {
                                zMatches = matches(next);
                            } catch (Throwable th2) {
                            }
                            if (!zMatches) {
                                arrayList.add(next);
                            }
                        }
                    }
                }
            }
            for (i = 0; i < arrayList.size(); i++) {
                unhideNow((View) arrayList.get(i));
            }
            if (arrayList.size() > 0) {
                HookKit.log(4, "HideCustom: 取消规则后恢复 " + arrayList.size() + " 个控件");
            }
        } catch (Throwable th3) {
        }
    }

    static void restoreAll() {
        try {
            ArrayList arrayList = new ArrayList();
            WeakHashMap<View, Boolean> weakHashMap = HIDDEN;
            synchronized (weakHashMap) {
                arrayList.addAll(weakHashMap.keySet());
            }
            for (int i = 0; i < arrayList.size(); i++) {
                unhideNow((View) arrayList.get(i));
            }
            HookKit.log(4, "HideCustom: 已恢复全部 " + arrayList.size() + " 个控件");
        } catch (Throwable th) {
        }
    }

    static String ruleKey(Activity activity, View view) {
        try {
            String strCachedKey = cachedKey(view);
            String strStructKey = structKey(view);
            if (!(strCachedKey != null && strCachedKey.startsWith("id:")) || countMatches(activity, strCachedKey) > 1) {
                return ((strStructKey == null || countMatches(activity, strStructKey) > 1) && strCachedKey != null) ? strCachedKey : strStructKey;
            }
            return strCachedKey;
        } catch (Throwable th) {
            return null;
        }
    }

    static int countMatches(Activity activity, String str) {
        if (activity == null || str == null) {
            return 1;
        }
        try {
            int iCountIn = countIn(activity.getWindow().getDecorView(), str, str.startsWith("tree:"), 0, new int[]{0});
            if (iCountIn <= 0) {
                return 1;
            }
            return iCountIn;
        } catch (Throwable th) {
            return 1;
        }
    }

    
    private static int countIn(View view, String str, boolean z, int i, int[] iArr) {
        int iCountIn;
        int i2 = 0;
        if (view != null && i <= 40) {
            try {
                int i3 = iArr[0];
                if (i3 < 800) {
                    iArr[0] = i3 + 1;
                    if (view.getVisibility() == 0) {
                        if (str.equals(z ? structKey(view) : cachedKey(view))) {
                            iCountIn = 1;
                        } else {
                            iCountIn = 0;
                        }
                    } else {
                        iCountIn = 0;
                    }
                    try {
                        if (view instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) view;
                            while (i2 < viewGroup.getChildCount()) {
                                iCountIn += countIn(viewGroup.getChildAt(i2), str, z, i + 1, iArr);
                                i2++;
                            }
                            return iCountIn;
                        }
                        return iCountIn;
                    } catch (Throwable th) {
                        i2 = iCountIn;
                    }
                }
            } catch (Throwable th2) {
            }
            return i2;
        }
        return 0;
    }

    static String currentKey(View view) {
        try {
            return ruleKey(previewAct, view);
        } catch (Throwable th) {
            return null;
        }
    }

    static String structKey(View view) {
        String strCachedKey;
        if (view == null) {
            return null;
        }
        try {
            ArrayList arrayList = new ArrayList();
            View view2 = view;
            int i = 0;
            while (true) {
                if (i < 6) {
                    ViewParent parent = view2.getParent();
                    if (parent instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) parent;
                        arrayList.add(0, shortCls(view2.getClass().getName()) + "#" + sibIndex(viewGroup, view2));
                        strCachedKey = cachedKey(viewGroup);
                        if (strCachedKey != null && strCachedKey.startsWith("id:")) {
                            break;
                        }
                        i++;
                        view2 = viewGroup;
                    }
                }
                strCachedKey = null;
                break;
            }
            if (strCachedKey == null) {
                ViewParent parent2 = view.getParent();
                if (!(parent2 instanceof ViewGroup)) {
                    return null;
                }
                strCachedKey = "cls:" + shortCls(parent2.getClass().getName());
            }
            StringBuilder sb = new StringBuilder("tree:");
            sb.append(strCachedKey);
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
                sb.append('|').append((String) arrayList.get(i2));
            }
            return sb.toString();
        } catch (Throwable th) {
            return null;
        }
    }

    private static int sibIndex(ViewGroup viewGroup, View view) {
        int i = 0;
        try {
            int childCount = viewGroup.getChildCount();
            int i2 = 0;
            while (i < childCount) {
                try {
                    View childAt = viewGroup.getChildAt(i);
                    if (childAt == view) {
                        return i2;
                    }
                    if (childAt != null && childAt.getClass() == view.getClass()) {
                        i2++;
                    }
                    i++;
                } catch (Throwable th) {
                    i = i2;
                    return i;
                }
            }
            return i2;
        } catch (Throwable th2) {
        }
    }

    static String keyKind(String str) {
        if (str == null) {
            return "无法记住";
        }
        if (str.startsWith("id:")) {
            return "id 规则 · 换视频也不会跑出来";
        }
        if (str.startsWith("tree:")) {
            return "位置规则 · 文案变了照样隐藏";
        }
        if (str.startsWith("text:")) {
            return "文字规则 · 换个视频文案不同就会失效";
        }
        if (str.startsWith("slot:")) {
            return "同类规则 · 同区域同类型控件全隐藏";
        }
        return str.startsWith("zone:") ? "整块区域规则" : "自定义规则";
    }

    static String keyKindShort(String str) {
        if (str == null) {
            return Config.SPONSOR_CODE;
        }
        if (str.startsWith("id:")) {
            return "跨视频有效";
        }
        if (str.startsWith("tree:")) {
            return "按位置记 · 跨视频有效";
        }
        if (str.startsWith("text:")) {
            return "按文字记 · 换视频会失效";
        }
        if (str.startsWith("slot:")) {
            return "同类全隐藏";
        }
        return str.startsWith("zone:") ? "整块区域" : Config.SPONSOR_CODE;
    }

    static String shortKey(String str) {
        if (str == null) {
            return Config.SPONSOR_CODE;
        }
        try {
            if (str.length() > 44) {
                str = str.substring(0, 44) + "…";
            }
            return str;
        } catch (Throwable th) {
            return Config.SPONSOR_CODE;
        }
    }

    static String slotKey(String str, View view) {
        try {
            return "slot:" + str + "|" + view.getClass().getName();
        } catch (Throwable th) {
            return null;
        }
    }

    private static boolean hasSlotRule() {
        return hasSlotFlag;
    }

    private static String cachedKey(View view) {
        try {
            int id = view.getId();
            if (id != MAC_TEXT && id != 0) {
                WeakHashMap<View, String> weakHashMap = KEY_CACHE;
                String str = weakHashMap.get(view);
                if (str != null) {
                    return str;
                }
                String strKeyOf = keyOf(view);
                if (strKeyOf != null && strKeyOf.startsWith("id:")) {
                    weakHashMap.put(view, strKeyOf);
                }
                return strKeyOf;
            }
            return keyOf(view);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void sweep(Activity activity, View view, int i, int[] iArr) {
        if (view == null || i > 40) {
            return;
        }
        try {
            int i2 = iArr[0];
            if (i2 >= 1500) {
                return;
            }
            iArr[0] = i2 + 1;
            String strMatchedKey = matchedKey(view, false);
            if (strMatchedKey != null) {
                if (view.getVisibility() != 8) {
                    hideNow(view);
                    learnName(strMatchedKey, view);
                }
            } else if (isHiddenByUs(view)) {
                unhideNow(view);
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i3 = 0; i3 < childCount; i3++) {
                    sweep(activity, viewGroup.getChildAt(i3), i + 1, iArr);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean hasZoneRule() {
        return hasZoneFlag;
    }

    static String keyOf(View view) {
        String strResName;
        try {
            int id = view.getId();
            if (id != MAC_TEXT && id != 0 && (strResName = resName(view, id)) != null && strResName.length() > 0) {
                return "id:" + strResName;
            }
            CharSequence charSequenceTextOf = textOf(view);
            if (charSequenceTextOf != null) {
                String strTrim = charSequenceTextOf.toString().trim();
                if (strTrim.length() <= 0 || strTrim.length() > 40) {
                    return null;
                }
                return "text:" + strTrim;
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static String resName(View view, int i) {
        try {
            String resourceName = view.getResources().getResourceName(i);
            int iIndexOf = resourceName.indexOf(47);
            return iIndexOf >= 0 ? resourceName.substring(iIndexOf + 1) : resourceName;
        } catch (Throwable th) {
            return null;
        }
    }

    private static CharSequence textOf(View view) {
        CharSequence text;
        try {
            if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null && text.length() > 0) {
                return text;
            }
            CharSequence contentDescription = view.getContentDescription();
            if (contentDescription == null || contentDescription.length() <= 0) {
                return null;
            }
            return contentDescription;
        } catch (Throwable th) {
            return null;
        }
    }

    
    public static String labelOf(View view) {
        return labelOf(view, null, 0);
    }

    private static String labelOf(View view, String str, int i) {
        try {
            CharSequence charSequenceTextOf = textOf(view);
            if (charSequenceTextOf != null) {
                String strReplace = charSequenceTextOf.toString().trim().replace('\n', ' ');
                if (strReplace.length() > 16) {
                    strReplace = strReplace.substring(0, 16) + "…";
                }
                if (strReplace.length() > 0) {
                    return strReplace;
                }
            }
        } catch (Throwable th) {
        }
        try {
            Object tag = view.getTag();
            if (tag instanceof CharSequence) {
                String strReplace2 = tag.toString().trim().replace('\n', ' ');
                if (strReplace2.length() > 0 && strReplace2.length() <= 16) {
                    return strReplace2;
                }
            }
        } catch (Throwable th2) {
        }
        String strInnerTexts = innerTexts(view, 3);
        if (strInnerTexts.length() > 0) {
            return (view instanceof ViewGroup ? "整块：" : Config.SPONSOR_CODE) + strInnerTexts;
        }
        String strKindCn = kindCn(view);
        return i > 0 ? strKindCn + " " + i : strKindCn;
    }

    private static String innerTexts(View view, int i) {
        StringBuilder sb = new StringBuilder();
        try {
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet();
            collectTexts(view, linkedHashSet, 0, i);
            for (String str : linkedHashSet) {
                if (sb.length() > 0) {
                    sb.append(" · ");
                }
                sb.append(str);
                i += MAC_TEXT;
                if (i <= 0) {
                    break;
                }
            }
        } catch (Throwable th) {
        }
        return sb.toString();
    }

    private static void collectTexts(View view, Set<String> set, int i, int i2) {
        if (view == null || i > 4) {
            return;
        }
        try {
            if (set.size() >= i2) {
                return;
            }
            CharSequence charSequenceTextOf = textOf(view);
            if (charSequenceTextOf != null) {
                String strReplace = charSequenceTextOf.toString().trim().replace('\n', ' ');
                if (strReplace.length() > 0 && strReplace.length() <= MIN_SIZE_DP) {
                    set.add(strReplace);
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i3 = 0; i3 < childCount; i3++) {
                    collectTexts(viewGroup.getChildAt(i3), set, i + 1, i2);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static String kindCn(View view) {
        try {
            String name = view.getClass().getName();
            if (view instanceof TextView) {
                if (view instanceof Button) {
                    return "按钮";
                }
                if (view instanceof Switch) {
                    return "开关";
                }
                if (view instanceof CheckBox) {
                    return "勾选框";
                }
                return view instanceof EditText ? "输入框" : "文字";
            }
            if (view instanceof ImageView) {
                return view instanceof ImageButton ? "图标按钮" : "图标";
            }
            if (!name.contains("SurfaceView") && !name.contains("TextureView")) {
                if (!name.contains("RecyclerView") && !name.contains("ViewPager") && !name.contains("ListView")) {
                    if (!name.contains("ProgressBar") && !name.contains("Loading")) {
                        if (name.contains("SeekBar")) {
                            return "拖动条";
                        }
                        if (name.contains("Compose")) {
                            return "界面块";
                        }
                        if (name.contains("WebView")) {
                            return "网页";
                        }
                        if (name.contains("ScrollView")) {
                            return "滚动区";
                        }
                        return view instanceof ViewGroup ? "整块区域" : "控件";
                    }
                    return "进度/加载";
                }
                return "列表";
            }
            return "视频画面";
        } catch (Throwable th) {
            return "控件";
        }
    }

    private static String describe(Activity activity, View view) {
        String str;
        String str2;
        StringBuilder sb = new StringBuilder();
        try {
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            int i = activity.getResources().getDisplayMetrics().widthPixels;
            int i2 = activity.getResources().getDisplayMetrics().heightPixels;
            int width = iArr[0] + (view.getWidth() / 2);
            int height = iArr[1] + (view.getHeight() / 2);
            if (height < i2 / 3) {
                str = "顶部";
            } else {
                str = height > (i2 * 2) / 3 ? "底部" : "中部";
            }
            sb.append(str);
            StringBuilder sbAppend = sb.append((char) 183);
            if (width < i / 3) {
                str2 = "靠左";
            } else {
                str2 = width > (i * 2) / 3 ? "靠右" : "居中";
            }
            sbAppend.append(str2);
            sb.append(" · ").append(kindCn(view));
            sb.append(" · ").append(view.getWidth()).append('x').append(view.getHeight());
            if (view.isClickable()) {
                sb.append(" · 可点");
            }
        } catch (Throwable th) {
        }
        return sb.toString();
    }

    private static View buildKeyRow(final Activity activity, final String str, final String str2, String str3, final boolean z) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, str2, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str3, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked((z ? loadKeys(Config.KEY_CLEAN_KEEP) : keys).contains(str));
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.HideCustom.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                try {
                    LinkedHashSet linkedHashSet = new LinkedHashSet(z ? HideCustom.loadKeys(Config.KEY_CLEAN_KEEP) : HideCustom.keys);
                    if (z2) {
                        linkedHashSet.add(str);
                    } else {
                        linkedHashSet.remove(str);
                    }
                    if (!z) {
                        Set unused = HideCustom.keys = linkedHashSet;
                        HideCustom.saveKeys(linkedHashSet);
                        HideCustom.restoreStale();
                        HideCustom.sweepNow();
                        Toast.makeText(activity, (z2 ? "已隐藏 " : "已恢复 ") + str2, 0).show();
                        return;
                    }
                    HideCustom.saveKeys(Config.KEY_CLEAN_KEEP, linkedHashSet);
                    Toast.makeText(activity, (z2 ? "清屏时保留 " : "不再保留 ") + str2 + "（下次清屏生效）", 0).show();
                } catch (Throwable th) {
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    private static String shortCls(String str) {
        try {
            int iLastIndexOf = str.lastIndexOf(46);
            return iLastIndexOf >= 0 ? str.substring(iLastIndexOf + 1) : str;
        } catch (Throwable th) {
            return str;
        }
    }

    private static View buildCustomRow(final Activity activity, final String str, String str2, String str3, final boolean z) {
        boolean z2;
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (str == null || !str.startsWith("id:")) {
            z2 = false;
        } else {
            z2 = true;
        }
        if (str2 == null || str2.length() <= 0) {
            str2 = str3;
        }
        String str4 = z2 ? str : str2;
        String str5 = z2 ? str2 + " · " + keyKindShort(str) : shortKey(str) + "\u3000" + keyKindShort(str);
        linearLayout2.addView(Ui.text(activity, str4, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str5, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 3.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(true);
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.HideCustom.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                if (z3) {
                    return;
                }
                try {
                    LinkedHashSet linkedHashSet = new LinkedHashSet(z ? HideCustom.loadKeys(Config.KEY_CLEAN_KEEP) : HideCustom.keys);
                    linkedHashSet.remove(str);
                    if (z) {
                        HideCustom.saveKeys(Config.KEY_CLEAN_KEEP, linkedHashSet);
                    } else {
                        Set unused = HideCustom.keys = linkedHashSet;
                        HideCustom.saveKeys(linkedHashSet);
                        HideCustom.forgetName(str);
                        HideCustom.restoreStale();
                        HideCustom.sweepNow();
                    }
                    Toast.makeText(activity, "已取消该规则，控件已恢复", 0).show();
                } catch (Throwable th) {
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    private static View buildMasterRow(final Activity activity, final AlertDialog alertDialog, final LinearLayout linearLayout, final ScrollView scrollView, final boolean z, final Runnable runnable, final boolean z2) {
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(1);
        linearLayout3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(Ui.text(activity, "隐藏控件（总开关）", 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, "关掉 = 下面的勾选和福袋 / 商城全部不生效，已隐藏的立刻恢复。", 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout3.addView(textViewText);
        linearLayout2.addView(linearLayout3);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        iosSwitch.setChecked(masterOn());
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.HideCustom.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                try {
                    ConfigIO.put(Config.KEY_PENDANT, z3);
                    boolean unused = HideCustom.sMasterOn = z3;
                    long unused2 = HideCustom.sMasterAt = System.currentTimeMillis();
                    if (!z3) {
                        HideCustom.restoreAll();
                        try {
                            HidePendant.restoreAll();
                        } catch (Throwable th) {
                        }
                    }
                    RemoveFeedVideoAds.coreLog(HideCustom.NAME, "总开关 → " + (z3 ? "开" : "关，已恢复全部隐藏"));
                    HideCustom.reloadKeys();
                    Toast.makeText(activity, (z3 ? "已开启" : "已关闭") + " 隐藏控件（总开关）· 刷新屏幕生效", 0).show();
                    HideCustom.fill(activity, linearLayout, alertDialog, scrollView, z, runnable, z2);
                } catch (Throwable th2) {
                }
            }
        });
        linearLayout2.addView(iosSwitch);
        return linearLayout2;
    }

    private static View buildPresetRow(final Activity activity, final String str, final String str2, String str3, final boolean z) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, str, 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, str3, 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        boolean zDef = Config.def(str2);
        try {
            zDef = ConfigIO.getBoolean(ConfigIO.readAll(), str2, Config.def(str2));
        } catch (Throwable th) {
        }
        iosSwitch.setChecked(zDef);
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.HideCustom.4
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                String str4;
                try {
                    ConfigIO.put(str2, z2);
                    if (!z) {
                        str4 = "重启红果生效";
                    } else if (CleanScreen.isCleaningNow()) {
                        str4 = "双击恢复后再清屏生效";
                    } else {
                        str4 = "刷新屏幕生效";
                    }
                    Toast.makeText(activity, (z2 ? "已勾选 " : "已取消 ") + str + " · " + str4, 0).show();
                } catch (Throwable th2) {
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    
    public static void reloadKeys() {
        keys = masterOn() ? loadKeys(Config.KEY_HIDE_CUSTOM) : new LinkedHashSet<>();
        refreshRuleFlags();
    }

    
    public static void saveKeys(Set<String> set) {
        saveKeys(Config.KEY_HIDE_CUSTOM, set);
        keys = new LinkedHashSet(set);
        refreshRuleFlags();
    }

    static void saveKeys(String str, Set<String> set) {
        try {
            Map<String, String> all = ConfigIO.readAll();
            StringBuilder sb = new StringBuilder();
            for (String str2 : set) {
                if (sb.length() > 0) {
                    sb.append(';');
                }
                sb.append(str2);
            }
            all.put(str, sb.toString());
            ConfigIO.writeAll(all);
        } catch (Throwable th) {
            HookKit.log(4, "HideCustom: 保存失败 " + th);
        }
    }

    static int count() {
        try {
            return keys.size();
        } catch (Throwable th) {
            return 0;
        }
    }

    static void rememberName(String str, String str2) {
        if (str == null || str2 == null) {
            return;
        }
        try {
            String strReplace = str2.trim().replace('\n', ' ').replace("\r", " ");
            if (strReplace.length() > 24) {
                strReplace = strReplace.substring(0, 24);
            }
            if (strReplace.length() == 0 || strReplace.equals(nameOf(str))) {
                return;
            }
            Map<String, String> all = ConfigIO.readAll();
            all.put(NAME_PREFIX + str, strReplace);
            ConfigIO.writeAll(all);
        } catch (Throwable th) {
        }
    }

    static String nameOf(String str) {
        if (str == null) {
            return null;
        }
        try {
            String str2 = ConfigIO.readAll().get(NAME_PREFIX + str);
            if (str2 == null) {
                return null;
            }
            String strTrim = str2.trim();
            if (strTrim.length() == 0) {
                return null;
            }
            return strTrim;
        } catch (Throwable th) {
            return null;
        }
    }

    static void forgetName(String str) {
        if (str == null) {
            return;
        }
        try {
            NAMED.remove(str);
            Map<String, String> all = ConfigIO.readAll();
            if (all.remove(NAME_PREFIX + str) != null) {
                ConfigIO.writeAll(all);
            }
        } catch (Throwable th) {
        }
    }

    private static void learnName(String str, View view) {
        if (str == null) {
            return;
        }
        try {
            if (str.startsWith("zone:")) {
                return;
            }
            HashSet<String> hashSet = NAMED;
            if (hashSet.contains(str)) {
                return;
            }
            if (nameOf(str) == null) {
                rememberName(str, labelOf(view));
            }
            hashSet.add(str);
        } catch (Throwable th) {
        }
    }

    static void fillMissingNames(Activity activity, List<String> list) {
        if (activity == null || list == null) {
            return;
        }
        try {
            if (list.isEmpty()) {
                return;
            }
            HashSet hashSet = new HashSet();
            for (int i = 0; i < list.size(); i++) {
                String str = list.get(i);
                if (str != null && str.startsWith("id:") && nameOf(str) == null) {
                    hashSet.add(str);
                }
            }
            if (hashSet.isEmpty()) {
                return;
            }
            HashMap map = new HashMap();
            scanNames(activity.getWindow().getDecorView(), hashSet, map, 0, new int[]{0});
            for (Map.Entry entry : map.entrySet()) {
                rememberName((String) entry.getKey(), (String) entry.getValue());
            }
        } catch (Throwable th) {
        }
    }

    private static void scanNames(View view, Set<String> set, Map<String, String> map, int i, int[] iArr) {
        String strCachedKey;
        if (view == null || i > 40) {
            return;
        }
        try {
            int i2 = iArr[0];
            if (i2 >= 900) {
                return;
            }
            iArr[0] = i2 + 1;
            if (set.size() > map.size() && (strCachedKey = cachedKey(view)) != null && set.contains(strCachedKey) && !map.containsKey(strCachedKey)) {
                map.put(strCachedKey, labelOf(view));
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i3 = 0; i3 < childCount; i3++) {
                    scanNames(viewGroup.getChildAt(i3), set, map, i + 1, iArr);
                }
            }
        } catch (Throwable th) {
        }
    }

    static void showPicker(Activity activity) {
        showPickerDialog(activity, false, null, true);
    }

    static void showPicker(Activity activity, Runnable runnable) {
        showPickerDialog(activity, false, runnable, true);
    }

    static void showPicker(Activity activity, Runnable runnable, boolean z) {
        showPickerDialog(activity, false, runnable, z);
    }

    static void showKeepPicker(Activity activity) {
        showPickerDialog(activity, true, null, true);
    }

    static void showKeepPicker(Activity activity, Runnable runnable) {
        showPickerDialog(activity, true, runnable, true);
    }

    static void showKeepPicker(Activity activity, Runnable runnable, boolean z) {
        showPickerDialog(activity, true, runnable, z);
    }

    static Set<String> loadKeys(String str) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        try {
            String str2 = ConfigIO.readAll().get(str);
            if (str2 != null) {
                for (String str3 : str2.split(";")) {
                    String strTrim = str3.trim();
                    if (strTrim.length() > 0) {
                        linkedHashSet.add(strTrim);
                    }
                }
            }
        } catch (Throwable th) {
        }
        return linkedHashSet;
    }

    private static void showPickerDialog(Activity activity, boolean z, Runnable runnable, boolean z2) {
        if (activity == null) {
            return;
        }
        try {
            if (activity.isFinishing()) {
                return;
            }
            if (!z) {
                reloadKeys();
            }
            ScrollView scrollView = new ScrollView(activity);
            scrollView.setBackgroundColor(-855305);
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 14.0f), Ui.dp(activity, 8.0f));
            scrollView.addView(linearLayout);
            int i = activity.getResources().getDisplayMetrics().widthPixels;
            scrollView.setLayoutParams(new ViewGroup.LayoutParams(MAC_TEXT, (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.62f)));
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(scrollView).create();
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
            try {
                Window window = alertDialogCreate.getWindow();
                if (window != null) {
                    window.setLayout((int) (i * 0.94f), -2);
                }
            } catch (Throwable th) {
            }
            fill(activity, linearLayout, alertDialogCreate, scrollView, z, runnable, z2);
        } catch (Throwable th2) {
            HookKit.log(4, "HideCustom: 打开选择窗口失败 " + th2);
        }
    }

    
    public static void fill(final Activity activity, LinearLayout linearLayout, final AlertDialog alertDialog, final ScrollView scrollView, final boolean z, final Runnable runnable, final boolean z2) {
        int scrollY;
        int i;
        String str;
        try {
            scrollY = scrollView.getScrollY();
        } catch (Throwable th) {
            scrollY = 0;
        }
        linearLayout.removeAllViews();
        try {
            linearLayout.addView(Ui.header(activity, z ? "清屏设置" : "控件设置", false, z2));
            if (z) {
                str = "勾选 = 双击清屏时保留它（弹幕、播放/暂停按钮在下面「功能项」里）。下次清屏生效。";
            } else {
                str = "打开窗口时会自动获取当前页面的控件；页面有变化也会自动刷新。勾选=隐藏，取消=恢复，立刻生效、重启也保留。";
            }
            TextView textViewText = Ui.text(activity, str, 12.5f, -7434605);
            textViewText.setPadding(0, 0, 0, Ui.dp(activity, 10.0f));
            linearLayout.addView(textViewText);
            if (z) {
                i = scrollY;
            } else {
                LinearLayout linearLayoutMacCard = Ui.macCard(activity);
                i = scrollY;
                try {
                    linearLayoutMacCard.addView(buildMasterRow(activity, alertDialog, linearLayout, scrollView, z, runnable, z2));
                    linearLayout.addView(linearLayoutMacCard);
                } catch (Throwable th2) {
                    th = th2;
                    HookKit.log(4, "HideCustom: 列表构建失败 " + th);
                }
            }
            if (z) {
                LinearLayout linearLayoutMacCard2 = Ui.macCard(activity);
                linearLayoutMacCard2.addView(buildPresetRow(activity, "双击清屏", Config.KEY_CLEAN, "画面双击只留视频，再双击恢复；单击仍是暂停。", true));
                linearLayoutMacCard2.addView(thinDivider(activity));
                linearLayoutMacCard2.addView(buildPresetRow(activity, "清屏提示", Config.KEY_TOAST_ON_LOAD, "清屏 / 恢复时的提示文字。", true));
                linearLayout.addView(linearLayoutMacCard2);
            }
            TextView textViewText2 = Ui.text(activity, z ? "功能控件保留设置" : "功能控件隐藏设置", 14.5f, r4);
            textViewText2.setPadding(Ui.dp(activity, 4.0f), 0, 0, Ui.dp(activity, 4.0f));
            linearLayout.addView(textViewText2);
            LinearLayout linearLayoutMacCard3 = Ui.macCard(activity);
            if (z) {
                linearLayoutMacCard3.addView(buildPresetRow(activity, "弹幕", Config.KEY_DANMAKU, "清屏时只留画面 + 弹幕。下次清屏生效", true));
                linearLayoutMacCard3.addView(thinDivider(activity));
                linearLayoutMacCard3.addView(buildPresetRow(activity, "播放 / 暂停按钮", Config.KEY_KEEP_PLAYBTN, "清屏时保留画面中央的播放/暂停按钮。下次清屏生效", true));
                linearLayoutMacCard3.addView(thinDivider(activity));
                linearLayoutMacCard3.addView(buildPresetRow(activity, "长按倍速提示", Config.KEY_KEEP_SPEEDTIP, "清屏时保留长按加速的那行字（「2倍速快进中 / 锁定倍速 / 退出倍速」）。下次清屏生效", true));
            } else {
                linearLayoutMacCard3.addView(buildPresetRow(activity, "福袋挂件（看剧赚钱的红包）", Config.KEY_HIDE_GIFT, "拦挂件事件分发 + 展示入口。重启红果生效", false));
                linearLayoutMacCard3.addView(thinDivider(activity));
                linearLayoutMacCard3.addView(buildPresetRow(activity, "商城（ShopMall）", Config.KEY_HIDE_SHOP, "赚钱 Tab 里的商城入口。重启红果生效", false));
                linearLayoutMacCard3.addView(thinDivider(activity));
                linearLayoutMacCard3.addView(buildPresetRow(activity, "赚钱 Tab（LuckyBenefit）", Config.KEY_HIDE_GOLD, "赚钱 Tab 里的福利/红包位。重启红果生效", false));
            }
            linearLayout.addView(linearLayoutMacCard3);
            String str2 = Config.KEY_CLEAN_KEEP;
            if (z) {
                loadKeys(Config.KEY_CLEAN_KEEP);
            }
            TextView textViewText3 = Ui.text(activity, z ? "固定区域（清屏时整块保留）" : "固定区域（整块隐藏）", 14.5f, -7434605);
            textViewText3.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 2.0f), 0, Ui.dp(activity, 4.0f));
            linearLayout.addView(textViewText3);
            String[][] strArr = {new String[]{"zone:顶栏", "顶栏", "标题 / 返回 / 更多那一条"}, new String[]{"zone:点赞栏", "点赞栏", "右侧操作栏（点赞、评论、收藏、分享…）"}, new String[]{"zone:底栏", "底栏", "底部导航栏（推荐 / 真人剧 / 我的…）"}, new String[]{"zone:文案", "文案", "页面里的文字"}};
            LinearLayout linearLayoutMacCard4 = Ui.macCard(activity);
            int i2 = 0;
            for (int i3 = 4; i2 < i3; i3 = 4) {
                String[] strArr2 = strArr[i2];
                linearLayoutMacCard4.addView(buildKeyRow(activity, strArr2[0], strArr2[1], strArr2[2], z));
                if (i2 != 3) {
                    linearLayoutMacCard4.addView(thinDivider(activity));
                }
                i2++;
            }
            linearLayout.addView(linearLayoutMacCard4);
            TextView textViewMacBtn = Ui.macBtn(activity, z ? "实时悬浮保留规则修改" : "实时悬浮隐藏规则修改", true);
            textViewMacBtn.setTextSize(15.5f);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(MAC_TEXT, Ui.dp(activity, 48.0f));
            layoutParams.topMargin = Ui.dp(activity, 12.0f);
            layoutParams.bottomMargin = Ui.dp(activity, 6.0f);
            textViewMacBtn.setLayoutParams(layoutParams);
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda23
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.lambda$fill$5(alertDialog, runnable, activity, z, view);
                }
            });
            linearLayout.addView(textViewMacBtn);
            TextView textViewMacBtn2 = Ui.macBtn(activity, z ? "自定义保留规则管理" : "自定义隐藏规则管理", false);
            textViewMacBtn2.setTextSize(15.5f);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(MAC_TEXT, Ui.dp(activity, 44.0f));
            layoutParams2.bottomMargin = Ui.dp(activity, 8.0f);
            textViewMacBtn2.setLayoutParams(layoutParams2);
            textViewMacBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda24
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.showRuleManager(activity, z, runnable, z2);
                }
            });
            linearLayout.addView(textViewMacBtn2);
            TextView textViewText4 = Ui.text(activity, "要挑单个控件（某个图标 / 文字）：点上面的「实时悬浮规则修改」，点哪选哪、存成精确规则。", 12.5f, -7434605);
            textViewText4.setPadding(Ui.dp(activity, 4.0f), Ui.dp(activity, 8.0f), 0, 0);
            linearLayout.addView(textViewText4);
            StringBuilder sbAppend = new StringBuilder().append("配置项：");
            if (!z) {
                str2 = Config.KEY_HIDE_CUSTOM;
            }
            TextView textViewText5 = Ui.text(activity, sbAppend.append(str2).append("（").append(ConfigIO.path()).append("）").toString(), 10.5f, -7434605);
            textViewText5.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
            linearLayout.addView(textViewText5);
            TextView textViewMacBtn3 = Ui.macBtn(activity, "完成", true);
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(MAC_TEXT, Ui.dp(activity, 44.0f));
            layoutParams3.topMargin = Ui.dp(activity, 12.0f);
            textViewMacBtn3.setLayoutParams(layoutParams3);
            textViewMacBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda25
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.lambda$fill$7(alertDialog, view);
                }
            });
            linearLayout.addView(textViewMacBtn3);
        } catch (Throwable th3) {
            th = th3;
            i = scrollY;
        }
        try {
            final int i4 = i;
            scrollView.post(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda26
                @Override // java.lang.Runnable
                public final void run() {
                    scrollView.scrollTo(0, i4);
                }
            });
        } catch (Throwable th4) {
        }
    }

    static /* synthetic */ void lambda$fill$5(AlertDialog alertDialog, Runnable runnable, Activity activity, boolean z, View view) {
        try {
            if (alertDialog.isShowing()) {
                alertDialog.dismiss();
            }
            if (runnable != null) {
                runnable.run();
            }
            showPreview(activity, z);
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$fill$7(AlertDialog alertDialog, View view) {
        if (alertDialog != null) {
            try {
                if (alertDialog.isShowing()) {
                    alertDialog.dismiss();
                }
            } catch (Throwable th) {
            }
        }
    }

    
    public static void showRuleManager(Activity activity, final boolean z, Runnable runnable, boolean z2) {
        String string;
        if (activity == null) {
            return;
        }
        try {
            if (activity.isFinishing()) {
                return;
            }
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            LinearLayout linearLayout = new LinearLayout(activity);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(Ui.dp(activity, 14.0f), Ui.dp(activity, 12.0f), Ui.dp(activity, 14.0f), Ui.dp(activity, 10.0f));
            linearLayout.addView(Ui.header(activity, z ? "自定义保留规则管理" : "自定义隐藏规则管理", false, z2));
            Set<String> setLoadKeys = z ? loadKeys(Config.KEY_CLEAN_KEEP) : keys;
            ArrayList arrayList = new ArrayList();
            for (String str : setLoadKeys) {
                if (str != null && !str.startsWith("zone:")) {
                    arrayList.add(str);
                }
            }
            LinearLayout linearLayoutMacCard = Ui.macCard(activity);
            if (arrayList.isEmpty()) {
                TextView textViewText = Ui.text(activity, "还没有自定义规则。\n用「实时悬浮规则修改」点哪个控件即保存。", 12.5f, -7434605);
                textViewText.setPadding(0, Ui.dp(activity, 6.0f), 0, 0);
                linearLayoutMacCard.addView(textViewText);
            } else {
                fillMissingNames(activity, arrayList);
                TextView textViewText2 = Ui.text(activity, "共 " + arrayList.size() + " 条 · 关闭开关即删除", 12.5f, -7434605);
                textViewText2.setPadding(0, 0, 0, Ui.dp(activity, 4.0f));
                linearLayoutMacCard.addView(textViewText2);
                for (int i = 0; i < arrayList.size(); i++) {
                    String str2 = (String) arrayList.get(i);
                    if (str2.startsWith("text:")) {
                        string = "文字：" + str2.substring(5);
                    } else {
                        boolean zStartsWith = str2.startsWith("slot:");
                        String strSubstring = Config.SPONSOR_CODE;
                        if (zStartsWith) {
                            String[] strArrSplit = str2.substring(5).split("\\|");
                            StringBuilder sbAppend = new StringBuilder().append("同类控件：").append(strArrSplit.length > 0 ? strArrSplit[0] : Config.SPONSOR_CODE).append(" · ");
                            if (strArrSplit.length > 1) {
                                strSubstring = shortCls(strArrSplit[1]);
                            }
                            string = sbAppend.append(strSubstring).toString();
                        } else if (str2.startsWith("tree:")) {
                            String[] strArrSplit2 = str2.split("\\|");
                            if (strArrSplit2.length > 0) {
                                strSubstring = strArrSplit2[strArrSplit2.length - 1];
                            }
                            int iIndexOf = strSubstring.indexOf(35);
                            if (iIndexOf > 0) {
                                strSubstring = strSubstring.substring(0, iIndexOf);
                            }
                            String strShortCls = shortCls(strSubstring);
                            string = "位置规则：" + (strShortCls.length() > 0 ? strShortCls : "控件");
                        } else {
                            string = str2.startsWith("id:") ? "控件" : str2;
                        }
                    }
                    linearLayoutMacCard.addView(buildCustomRow(activity, str2, nameOf(str2), string, z));
                    if (i != arrayList.size() - 1) {
                        linearLayoutMacCard.addView(thinDivider(activity));
                    }
                }
            }
            linearLayout.addView(linearLayoutMacCard);
            TextView textViewMacBtn = Ui.macBtn(activity, "完成", true);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(MAC_TEXT, Ui.dp(activity, 44.0f));
            layoutParams.topMargin = Ui.dp(activity, 12.0f);
            textViewMacBtn.setLayoutParams(layoutParams);
            textViewMacBtn.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.lambda$showRuleManager$9(alertDialogArr, view);
                }
            });
            linearLayout.addView(textViewMacBtn);
            AlertDialog alertDialogCreate = new AlertDialog.Builder(activity).setView(linearLayout).create();
            alertDialogArr[0] = alertDialogCreate;
            Ui.darkDialog(alertDialogCreate, activity);
            alertDialogCreate.show();
            alertDialogCreate.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnDismissListener
                public final void onDismiss(DialogInterface dialogInterface) {
                    HideCustom.lambda$showRuleManager$10(z, dialogInterface);
                }
            });
        } catch (Throwable th) {
            HookKit.log(4, "HideCustom: 规则管理窗失败 " + th);
        }
    }

    static /* synthetic */ void lambda$showRuleManager$9(AlertDialog[] alertDialogArr, View view) {
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
    }

    static /* synthetic */ void lambda$showRuleManager$10(boolean z, DialogInterface dialogInterface) {
        if (!z) {
            try {
                reloadKeys();
            } catch (Throwable th) {
            }
        }
    }

    private static int countMatched() {
        try {
            Activity activity = previewAct;
            if (activity == null) {
                return 0;
            }
            List<View> listCollect = collect(activity);
            int i = 0;
            for (int i2 = 0; i2 < listCollect.size(); i2++) {
                if (matches(listCollect.get(i2))) {
                    i++;
                }
            }
            return i;
        } catch (Throwable th) {
            return 0;
        }
    }

    static void showPreview(Activity activity) {
        showPreview(activity, false);
    }

    static void showPreview(Activity activity, boolean z) {
        if (activity != null) {
            try {
                if (!activity.isFinishing() && !previewOn) {
                    if (!z) {
                        reloadKeys();
                    }
                    previewKeep = z;
                    previewAct = activity;
                    FrameLayout frameLayout = new FrameLayout(activity);
                    frameLayout.setTag(OVERLAY_TAG, Boolean.TRUE);
                    previewBox = new View(activity);
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(872364848);
                    gradientDrawable.setStroke(Ui.dp(activity, 2.0f), -50384);
                    gradientDrawable.setCornerRadius(Ui.dp(activity, 4.0f));
                    previewBox.setBackground(gradientDrawable);
                    previewBox.setVisibility(8);
                    frameLayout.addView(previewBox, new FrameLayout.LayoutParams(0, 0));
                    previewPanel = buildPanel(activity);
                    FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(panelW(activity), -2);
                    layoutParams.topMargin = Ui.dp(activity, 110.0f);
                    layoutParams.leftMargin = Ui.dp(activity, 10.0f);
                    frameLayout.addView(previewPanel, layoutParams);
                    previewRoot = frameLayout;
                    frameLayout.addOnAttachStateChangeListener(new AnonymousClass5());
                    ((ViewGroup) activity.getWindow().getDecorView()).addView(frameLayout, new FrameLayout.LayoutParams(MAC_TEXT, MAC_TEXT));
                    previewOn = true;
                    refreshPreview();
                }
            } catch (Throwable th) {
                HookKit.log(4, "HideCustom: 打开预览失败 " + th);
            }
        }
    }

    
    class AnonymousClass5 implements View.OnAttachStateChangeListener {
        AnonymousClass5() {
        }

        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewAttachedToWindow(View view) {
        }

        @Override // android.view.View.OnAttachStateChangeListener
        public void onViewDetachedFromWindow(View view) {
            if (HideCustom.previewOn) {
                HideCustom.H.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideCustom$5$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        HideCustom.rehookPreview();
                    }
                }, 400L);
            }
        }
    }

    private static void adoptPreview(Activity activity) {
        try {
            if (previewOn && previewRoot != null && activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                View decorView = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
                if (decorView instanceof ViewGroup) {
                    boolean z = previewAct != activity;
                    if (z || previewRoot.getParent() != decorView) {
                        if (previewRoot.getParent() instanceof ViewGroup) {
                            ((ViewGroup) previewRoot.getParent()).removeView(previewRoot);
                        }
                        ((ViewGroup) decorView).addView(previewRoot, new FrameLayout.LayoutParams(MAC_TEXT, MAC_TEXT));
                        previewAct = activity;
                        if (z) {
                            refreshPreview();
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void rehookPreview() {
        View view;
        try {
            if (previewOn && (view = previewRoot) != null && view.getParent() == null) {
                Activity activity = top != null ? top : previewAct;
                if (activity == null) {
                    return;
                }
                adoptPreview(activity);
                HookKit.log(4, "HideCustom: 浮窗被宿主摘掉 → 已挂回 " + (previewRoot.getParent() != null ? activity.getClass().getSimpleName() : "失败"));
            }
        } catch (Throwable th) {
        }
    }

    static void raisePreview() {
        View view;
        try {
            if (previewOn && (view = previewRoot) != null) {
                ViewParent parent = view.getParent();
                if (!(parent instanceof ViewGroup)) {
                    rehookPreview();
                } else {
                    ((ViewGroup) parent).bringChildToFront(previewRoot);
                    previewRoot.requestLayout();
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void closePreviewIfOrphan() {
        try {
            if (previewOn && previewRoot != null) {
                Activity activity = previewAct;
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    Activity activity2 = top;
                    if (activity2 == null || activity2.isFinishing() || activity2.isDestroyed()) {
                        HookKit.log(4, "HideCustom: 没有页面能接住浮窗了（退出红果）→ 关闭预览");
                        closePreview();
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void closePreview() {
        ViewGroup viewGroup;
        previewOn = false;
        try {
            View view = previewRoot;
            if (view == null) {
                viewGroup = null;
            } else {
                viewGroup = (ViewGroup) view.getParent();
            }
            if (viewGroup != null) {
                viewGroup.removeView(previewRoot);
            }
        } catch (Throwable th) {
        }
        previewRoot = null;
        previewPanel = null;
        previewBox = null;
        previewTarget = null;
        previewIdx = MAC_TEXT;
        previewOn = false;
    }

    private static View buildPanel(final Activity activity) {
        final LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(MAC_BG);
        gradientDrawable.setCornerRadius(Ui.dp(activity, 12.0f));
        gradientDrawable.setStroke(Ui.dp(activity, 1.0f), 872415231);
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(0, 0, 0, Ui.dp(activity, 9.0f));
        linearLayout.setElevation(Ui.dp(activity, 10.0f));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(Ui.dp(activity, 10.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 10.0f), Ui.dp(activity, 9.0f));
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(0);
        linearLayout3.setGravity(16);
        View viewMacDot = macDot(activity, DOT_RED);
        viewMacDot.setClickable(true);
        viewMacDot.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.closePreview();
            }
        });
        linearLayout3.addView(viewMacDot);
        linearLayout3.addView(macDot(activity, DOT_YELLOW));
        linearLayout3.addView(macDot(activity, DOT_GREEN));
        linearLayout2.addView(linearLayout3);
        TextView textViewText = Ui.text(activity, "控件预览", 14.5f, MAC_SUB);
        pvTitle = textViewText;
        textViewText.setGravity(17);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = Ui.dp(activity, 32.0f);
        pvTitle.setLayoutParams(layoutParams);
        linearLayout2.addView(pvTitle);
        TextView textViewText2 = Ui.text(activity, "关闭", 15.5f, ACCENT);
        textViewText2.setTypeface(Typeface.DEFAULT_BOLD);
        textViewText2.setPadding(Ui.dp(activity, 6.0f), Ui.dp(activity, 4.0f), 0, Ui.dp(activity, 4.0f));
        textViewText2.setClickable(true);
        textViewText2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.closePreview();
            }
        });
        linearLayout2.addView(textViewText2);
        linearLayout.addView(linearLayout2);
        linearLayout.addView(macHair(activity));
        linearLayout2.setOnTouchListener(new View.OnTouchListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda6
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return HideCustom.lambda$buildPanel$13(linearLayout, view, motionEvent);
            }
        });
        LinearLayout linearLayout4 = new LinearLayout(activity);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(Ui.dp(activity, 10.0f), Ui.dp(activity, 9.0f), Ui.dp(activity, 10.0f), 0);
        linearLayout.addView(linearLayout4);
        TextView textViewText3 = Ui.text(activity, Config.SPONSOR_CODE, 15.5f, MAC_GREEN);
        pvState = textViewText3;
        textViewText3.setTypeface(Typeface.DEFAULT, 1);
        pvState.setSingleLine(true);
        pvState.setEllipsize(TextUtils.TruncateAt.END);
        pvState.setPadding(0, 0, 0, Ui.dp(activity, 3.0f));
        linearLayout4.addView(pvState);
        TextView textViewText4 = Ui.text(activity, "扫描中…", 12.5f, MAC_SUB);
        pvInfo = textViewText4;
        textViewText4.setLineSpacing(Ui.dp(activity, 2.0f), 1.0f);
        pvInfo.setMaxLines(4);
        pvInfo.setEllipsize(TextUtils.TruncateAt.END);
        pvInfo.setHeight(Ui.dp(activity, 76.0f));
        pvInfo.setPadding(0, Ui.dp(activity, 3.0f), 0, Ui.dp(activity, 8.0f));
        linearLayout4.addView(pvInfo);
        LinearLayout linearLayout5 = new LinearLayout(activity);
        linearLayout5.setOrientation(1);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(MAC_CARD);
        gradientDrawable2.setCornerRadius(Ui.dp(activity, 8.0f));
        gradientDrawable2.setStroke(Ui.dp(activity, 1.0f), 452984831);
        linearLayout5.setBackground(gradientDrawable2);
        linearLayout5.setPadding(Ui.dp(activity, 2.0f), Ui.dp(activity, 2.0f), Ui.dp(activity, 2.0f), Ui.dp(activity, 2.0f));
        LinearLayout linearLayout6 = new LinearLayout(activity);
        pvListHost = linearLayout6;
        linearLayout6.setOrientation(1);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.addView(pvListHost);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(MAC_TEXT, Ui.dp(activity, 124.0f)));
        scrollView.setFillViewport(true);
        linearLayout5.addView(scrollView);
        pvScroll = scrollView;
        linearLayout4.addView(linearLayout5);
        LinearLayout linearLayoutRow = row(activity);
        linearLayoutRow.addView(macBtn(activity, "上一个", 0, false, 34, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.stepPreview(HideCustom.MAC_TEXT);
            }
        }));
        linearLayoutRow.addView(macBtn(activity, "下一个", 0, false, 34, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.stepPreview(1);
            }
        }));
        linearLayout4.addView(linearLayoutRow);
        LinearLayout linearLayoutRow2 = row(activity);
        TextView textViewMacBtn = macBtn(activity, previewKeep ? "清屏时保留它" : "隐藏这个控件", ACCENT, true, 36, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.togglePreviewTarget();
            }
        });
        pvToggle = textViewMacBtn;
        linearLayoutRow2.addView(textViewMacBtn);
        linearLayout4.addView(linearLayoutRow2);
        if (!previewKeep) {
            LinearLayout linearLayoutRow3 = row(activity);
            linearLayoutRow3.addView(macBtn(activity, "隐藏同类控件", 0, false, 34, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    HideCustom.togglePreviewSlot();
                }
            }));
            linearLayout4.addView(linearLayoutRow3);
        }
        LinearLayout linearLayoutRow4 = row(activity);
        TextView textViewMacBtn2 = macBtn(activity, "点选：关", 0, false, 34, null);
        pvPick = textViewMacBtn2;
        textViewMacBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.lambda$buildPanel$18(activity, view);
            }
        });
        linearLayoutRow4.addView(pvPick);
        linearLayout4.addView(linearLayoutRow4);
        LinearLayout linearLayoutRow5 = row(activity);
        linearLayoutRow5.addView(macBtn(activity, "刷新控件", 0, false, 34, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                HideCustom.refreshPreview();
            }
        }));
        linearLayoutRow5.addView(macBtn(activity, "保存", 0, false, 34, new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                Toast.makeText(activity, "已保存（立刻生效，重启也保留）", 0).show();
            }
        }));
        linearLayout4.addView(linearLayoutRow5);
        return linearLayout;
    }

    static /* synthetic */ boolean lambda$buildPanel$13(LinearLayout linearLayout, View view, MotionEvent motionEvent) {
        try {
            if (motionEvent.getActionMasked() == 0) {
                pvDragX = motionEvent.getRawX() - linearLayout.getX();
                pvDragY = motionEvent.getRawY() - linearLayout.getY();
                return true;
            }
            if (motionEvent.getActionMasked() == 2) {
                float rawX = motionEvent.getRawX() - pvDragX;
                float rawY = motionEvent.getRawY() - pvDragY;
                View view2 = previewRoot;
                if (view2 != null) {
                    rawX = Math.max(0.0f, Math.min(rawX, view2.getWidth() - linearLayout.getWidth()));
                    rawY = Math.max(0.0f, Math.min(rawY, previewRoot.getHeight() - linearLayout.getHeight()));
                }
                linearLayout.setX(rawX);
                linearLayout.setY(rawY);
                return true;
            }
            return true;
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$buildPanel$18(Activity activity, View view) {
        picking = !picking;
        ((TextView) view).setText(picking ? "点选：开（点屏幕选）" : "点选：关");
        if (!picking) {
            pickDownOutside = false;
        }
        Toast.makeText(activity, picking ? "点选已开：点屏幕上任意控件来选中" : "点选已关：屏幕可以正常操作", 0).show();
    }

    private static int panelW(Activity activity) {
        try {
            return Math.min(Ui.dp(activity, 216.0f), activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 20.0f));
        } catch (Throwable th) {
            return Ui.dp(activity, 210.0f);
        }
    }

    private static TextView macBtn(Activity activity, String str, int i, boolean z, int i2, View.OnClickListener onClickListener) {
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(14.5f);
        textView.setTypeface(Typeface.DEFAULT, 0);
        textView.setGravity(17);
        textView.setSingleLine(true);
        int iDp = Ui.dp(activity, 6.0f);
        int iDp2 = Ui.dp(activity, 4.0f);
        textView.setPadding(iDp, iDp2, iDp, iDp2);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(Ui.dp(activity, 6.0f));
        if (z) {
            gradientDrawable.setColor(i);
            textView.setTextColor(MAC_TEXT);
        } else {
            gradientDrawable.setColor(536870911);
            gradientDrawable.setStroke(Ui.dp(activity, 1.0f), 1509949439);
            textView.setTextColor(MAC_TEXT);
        }
        textView.setBackground(gradientDrawable);
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(activity, i2), 1.0f));
        textView.setOnClickListener(onClickListener);
        return textView;
    }

    private static View macDot(Activity activity, int i) {
        View view = new View(activity);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        view.setBackground(gradientDrawable);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(Ui.dp(activity, 11.0f), Ui.dp(activity, 11.0f));
        layoutParams.rightMargin = Ui.dp(activity, 7.0f);
        view.setLayoutParams(layoutParams);
        return view;
    }

    private static View macHair(Activity activity) {
        View view = new View(activity);
        view.setBackgroundColor(MAC_SEP);
        view.setLayoutParams(new LinearLayout.LayoutParams(MAC_TEXT, Math.max(1, Ui.dp(activity, 0.6f))));
        return view;
    }

    private static LinearLayout row(Activity activity) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(MAC_TEXT, -2);
        layoutParams.topMargin = Ui.dp(activity, 3.0f);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    private static TextView btn(Activity activity, String str, int i, boolean z, View.OnClickListener onClickListener) {
        TextView textViewButton = Ui.button(activity, str, i, z);
        textViewButton.setTextSize(14.5f);
        textViewButton.setSingleLine(true);
        textViewButton.setLayoutParams(new LinearLayout.LayoutParams(0, Ui.dp(activity, 36.0f), 1.0f));
        textViewButton.setOnClickListener(onClickListener);
        return textViewButton;
    }

    private static void fillPreviewList() {
        try {
            LinearLayout linearLayout = pvListHost;
            if (linearLayout == null) {
                return;
            }
            linearLayout.removeAllViews();
            int i = 0;
            while (i < previewList.size()) {
                final View view = previewList.get(i);
                boolean z = i == previewIdx;
                i++;
                TextView textViewText = Ui.text(act2(), i + ".  " + labelOf(view), 15.5f, z ? MAC_TEXT : -3684404);
                textViewText.setTypeface(Typeface.DEFAULT, z ? 1 : 0);
                if (z) {
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(ACCENT_DIM);
                    gradientDrawable.setCornerRadius(Ui.dp(act2(), 6.0f));
                    textViewText.setBackground(gradientDrawable);
                }
                textViewText.setSingleLine(true);
                textViewText.setEllipsize(TextUtils.TruncateAt.END);
                textViewText.setPadding(Ui.dp(act2(), 8.0f), Ui.dp(act2(), 5.0f), Ui.dp(act2(), 8.0f), Ui.dp(act2(), 5.0f));
                textViewText.setMinHeight(Ui.dp(act2(), 28.0f));
                textViewText.setOnClickListener(new View.OnClickListener() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda22
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view2) {
                        HideCustom.lambda$fillPreviewList$21(view, view2);
                    }
                });
                pvListHost.addView(textViewText);
            }
            centerSelectedRow();
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$fillPreviewList$21(View view, View view2) {
        try {
            if (previewOn) {
                int iIndexOf = previewList.indexOf(view);
                if (iIndexOf < 0) {
                    iIndexOf = 0;
                }
                previewIdx = iIndexOf;
                selectPreview(view);
            }
        } catch (Throwable th) {
            HookKit.log(4, "HideCustom: 列表点击失败 " + th);
        }
    }

    private static void centerSelectedRow() {
        final int i;
        try {
            final ScrollView scrollView = pvScroll;
            if (scrollView != null && (i = previewIdx) >= 0 && pvListHost != null) {
                scrollView.post(new Runnable() { // from class: com.hgdj.mod.HideCustom$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        HideCustom.lambda$centerSelectedRow$22(scrollView, i);
                    }
                });
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$centerSelectedRow$22(ScrollView scrollView, int i) {
        try {
            ScrollView scrollView2 = pvScroll;
            if (scrollView2 == scrollView || scrollView2 == null) {
                int iDp = Ui.dp(act2(), 28.0f);
                int top2 = i * iDp;
                if (pvListHost.getChildCount() > i) {
                    View childAt = pvListHost.getChildAt(i);
                    if (childAt.getHeight() > 0) {
                        iDp = childAt.getHeight();
                        top2 = childAt.getTop();
                    }
                }
                int height = top2 - ((scrollView.getHeight() - iDp) / 2);
                if (height < 0) {
                    height = 0;
                }
                scrollView.smoothScrollTo(0, height);
            }
        } catch (Throwable th) {
        }
    }

    private static Activity act2() {
        return previewAct;
    }

    
    public static void refreshPreview() {
        int i;
        try {
            Activity activity = previewAct;
            if (activity == null) {
                return;
            }
            View view = previewTarget;
            String strKeyOf = view == null ? null : keyOf(view);
            List<View> listCollect = collect(activity);
            previewList = listCollect;
            if (listCollect.isEmpty()) {
                previewIdx = MAC_TEXT;
                previewTarget = null;
                fillPreviewList();
                updatePreviewText();
                View view2 = previewBox;
                if (view2 != null) {
                    view2.setVisibility(8);
                    return;
                }
                return;
            }
            if (strKeyOf != null) {
                i = 0;
                while (true) {
                    if (i < listCollect.size()) {
                        if (strKeyOf.equals(keyOf(listCollect.get(i)))) {
                            break;
                        } else {
                            i++;
                        }
                    } else {
                        i = 0;
                        break;
                    }
                }
            } else {
                i = 0;
                break;
            }
            previewIdx = i;
            fillPreviewList();
            selectPreview(listCollect.get(i));
            try {
                Toast.makeText(previewAct, "已刷新 · 当前页面 " + listCollect.size() + " 个控件 · 命中规则 " + countMatched(), 0).show();
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
        }
    }

    
    public static void stepPreview(int i) {
        try {
            if (previewList.isEmpty()) {
                return;
            }
            int size = previewList.size();
            int i2 = (((previewIdx + i) % size) + size) % size;
            previewIdx = i2;
            selectPreview(previewList.get(i2));
        } catch (Throwable th) {
        }
    }

    private static void selectPreview(View view) {
        previewTarget = view;
        updatePreviewText();
        highlight(view);
        fillPreviewList();
    }

    private static void selectAt(Activity activity, float f, float f2) {
        View viewBestCandidate;
        try {
            View decorView = activity.getWindow().getDecorView();
            ArrayList arrayList = new ArrayList();
            hitTestAll(decorView, f, f2, arrayList);
            if (arrayList.isEmpty() || (viewBestCandidate = bestCandidate(activity, arrayList)) == null) {
                return;
            }
            while (viewBestCandidate != null && viewBestCandidate.getTag(OVERLAY_TAG) != null) {
                Object parent = viewBestCandidate.getParent();
                viewBestCandidate = parent instanceof View ? (View) parent : null;
            }
            if (viewBestCandidate == null) {
                return;
            }
            for (int i = 0; i < previewList.size(); i++) {
                if (previewList.get(i) == viewBestCandidate) {
                    previewIdx = i;
                    break;
                }
            }
            selectPreview(viewBestCandidate);
        } catch (Throwable th) {
        }
    }

    private static void hitTestAll(View view, float f, float f2, List<View> list) {
        if (view == null || list == null) {
            return;
        }
        try {
            if (view.getVisibility() == 0 && view.getTag(OVERLAY_TAG) == null && view.getAlpha() > 0.01f) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                if (view.getWidth() > 0 && view.getHeight() > 0) {
                    boolean z = false;
                    int i = iArr[0];
                    if (f < i || f > i + view.getWidth()) {
                        return;
                    }
                    int i2 = iArr[1];
                    if (f2 >= i2 && f2 <= i2 + view.getHeight()) {
                        if (view instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) view;
                            if (shouldDrillDown(viewGroup)) {
                                for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount += MAC_TEXT) {
                                    int size = list.size();
                                    hitTestAll(viewGroup.getChildAt(childCount), f, f2, list);
                                    if (list.size() > size) {
                                        z = true;
                                    }
                                }
                            }
                        }
                        if (!z) {
                            Rect rect = new Rect();
                            if (view.getGlobalVisibleRect(rect) && rect.width() > 0 && rect.height() > 0) {
                                list.add(view);
                            }
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean shouldDrillDown(ViewGroup viewGroup) {
        try {
            if (!viewGroup.isClickable() && !viewGroup.isLongClickable() && !viewGroup.isFocusable()) {
                viewGroup.getBackground();
                return true;
            }
            return true;
        } catch (Throwable th) {
            return true;
        }
    }

    private static View bestCandidate(Activity activity, List<View> list) {
        int iScoreOf;
        try {
            long jMax = Math.max(1L, ((long) activity.getResources().getDisplayMetrics().widthPixels) * ((long) activity.getResources().getDisplayMetrics().heightPixels));
            int i = Integer.MIN_VALUE;
            View view = null;
            for (int i2 = 0; i2 < list.size(); i2++) {
                View view2 = list.get(i2);
                if (view2 != null && (iScoreOf = scoreOf(view2, jMax)) > i) {
                    view = view2;
                    i = iScoreOf;
                }
            }
            return view;
        } catch (Throwable th) {
            if (list.isEmpty()) {
                return null;
            }
            return list.get(0);
        }
    }

    private static int scoreOf(View view, long j) {
        CharSequence text;
        int i = 0;
        try {
            i = (view.isClickable() || view.isLongClickable()) ? 100 : 0;
            if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null && text.length() > 0) {
                i += 60;
            }
            CharSequence contentDescription = view.getContentDescription();
            if (contentDescription != null && contentDescription.length() > 0) {
                i += 40;
            }
            if ((view instanceof ImageView) || (view instanceof TextView) || (view instanceof Button) || (view instanceof ImageButton)) {
                i += 30;
            }
            if (view.getBackground() != null) {
                i += 20;
            }
            float width = (((long) view.getWidth()) * ((long) view.getHeight())) / j;
            if (width > 0.6f) {
                return i - 80;
            }
            if (width > 0.3f) {
                return i - 40;
            }
            return width > 0.12f ? i - 15 : i;
        } catch (Throwable th) {
            return i;
        }
    }

    private static View hitTest(View view, float f, float f2) {
        try {
            ArrayList arrayList = new ArrayList();
            hitTestAll(view, f, f2, arrayList);
            if (arrayList.isEmpty()) {
                return null;
            }
            Activity activity = previewAct;
            return activity == null ? (View) arrayList.get(0) : bestCandidate(activity, arrayList);
        } catch (Throwable th) {
            return null;
        }
    }

    private static void updatePreviewText() {
        try {
            TextView textView = pvInfo;
            if (textView == null) {
                return;
            }
            if (previewTarget == null) {
                textView.setText("没扫到控件（点「刷新控件」重扫）");
                pvState.setText(Config.SPONSOR_CODE);
                return;
            }
            Activity activity = previewAct;
            String strKeyOf = previewKeep ? keyOf(previewTarget) : currentKey(previewTarget);
            boolean z = true;
            String str = (previewIdx + 1) + "/" + previewList.size() + "\u3000" + labelOf(previewTarget) + "\n" + describe(activity, previewTarget);
            if (!previewKeep) {
                str = str + "\n规则: " + (strKeyOf == null ? "无法记住" : strKeyOf) + "\n" + keyKind(strKeyOf);
            }
            try {
                String strFinerHint = finerHint(activity);
                if (strFinerHint != null) {
                    str = str + "\n" + strFinerHint;
                }
            } catch (Throwable th) {
            }
            pvInfo.setText(str);
            if (previewKeep) {
                if (strKeyOf == null || !loadKeys(Config.KEY_CLEAN_KEEP).contains(strKeyOf)) {
                    z = false;
                }
            } else if (strKeyOf == null || !keys.contains(strKeyOf)) {
                z = false;
            }
            boolean z2 = previewKeep;
            int i = MAC_GREEN;
            if (z2) {
                pvState.setText(z ? "状态：清屏时保留" : "状态：不保留（清屏会被隐藏）");
                TextView textView2 = pvState;
                if (!z) {
                    i = MAC_SUB;
                }
                textView2.setTextColor(i);
                TextView textView3 = pvToggle;
                if (textView3 != null) {
                    textView3.setText(z ? "取消保留" : "保留");
                    return;
                }
                return;
            }
            pvState.setText(z ? "状态：已隐藏" : "状态：显示中");
            TextView textView4 = pvState;
            if (z) {
                i = MAC_RED;
            }
            textView4.setTextColor(i);
            TextView textView5 = pvToggle;
            if (textView5 != null) {
                textView5.setText(z ? "恢复" : "隐藏");
            }
        } catch (Throwable th2) {
        }
    }

    private static String finerHint(Activity activity) {
        try {
            View view = previewTarget;
            if (view != null && activity != null) {
                if (((((long) view.getWidth()) * ((long) view.getHeight())) * 100) / Math.max(1L, ((long) activity.getResources().getDisplayMetrics().widthPixels) * ((long) activity.getResources().getDisplayMetrics().heightPixels)) < 20) {
                    return null;
                }
                ArrayList arrayList = new ArrayList();
                collectLeafCandidates(view, arrayList, 3);
                if (arrayList.isEmpty()) {
                    return "（整块容器，里面没有更细的控件）";
                }
                StringBuilder sb = new StringBuilder("↳ 里面有更细的：");
                for (int i = 0; i < arrayList.size(); i++) {
                    if (i > 0) {
                        sb.append(" / ");
                    }
                    sb.append(labelOf((View) arrayList.get(i)));
                }
                sb.append("（点「下一个」切换）");
                return sb.toString();
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static void collectLeafCandidates(View view, List<View> list, int i) {
        boolean z;
        if (view == null || list == null) {
            return;
        }
        try {
            if (list.size() < i && view.getVisibility() == 0 && view.getTag(OVERLAY_TAG) == null && view.getWidth() > 0 && view.getHeight() > 0) {
                if (!view.isClickable() && !view.isLongClickable() && (view.getContentDescription() == null || view.getContentDescription().length() <= 0)) {
                    z = ((view instanceof TextView) && ((TextView) view).getText() != null && ((TextView) view).getText().length() > 0) || (view instanceof ImageView);
                }
                if (z) {
                    list.add(view);
                    return;
                }
                if (view instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    for (int i2 = 0; i2 < viewGroup.getChildCount() && list.size() < i; i2++) {
                        collectLeafCandidates(viewGroup.getChildAt(i2), list, i);
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void togglePreviewSlot() {
        String strZoneOf;
        String strSlotKey;
        try {
            View view = previewTarget;
            Activity activity = previewAct;
            if (view == null || activity == null || (strSlotKey = slotKey((strZoneOf = zoneOf(activity, view)), view)) == null) {
                return;
            }
            LinkedHashSet linkedHashSet = new LinkedHashSet(keys);
            boolean z = !linkedHashSet.contains(strSlotKey);
            if (z) {
                linkedHashSet.add(strSlotKey);
            } else {
                linkedHashSet.remove(strSlotKey);
            }
            keys = linkedHashSet;
            saveKeys(linkedHashSet);
            if (z) {
                rememberName(strSlotKey, strZoneOf + " · " + kindCn(view));
            } else {
                forgetName(strSlotKey);
                restoreStale();
            }
            sweepNow();
            previewList = collect(activity);
            fillPreviewList();
            Toast.makeText(activity, (z ? "已隐藏同类：" : "已取消同类：") + strZoneOf + " · " + kindCn(view), 0).show();
            updatePreviewText();
        } catch (Throwable th) {
        }
    }

    
    public static void togglePreviewTarget() {
        try {
            View view = previewTarget;
            Activity activity = previewAct;
            if (view != null && activity != null) {
                String strKeyOf = previewKeep ? keyOf(view) : currentKey(view);
                if (strKeyOf == null) {
                    Toast.makeText(activity, "这个控件没有 id/文字，无法记住", 0).show();
                    return;
                }
                if (previewKeep) {
                    LinkedHashSet linkedHashSet = new LinkedHashSet(loadKeys(Config.KEY_CLEAN_KEEP));
                    boolean z = !linkedHashSet.contains(strKeyOf);
                    if (z) {
                        linkedHashSet.add(strKeyOf);
                    } else {
                        linkedHashSet.remove(strKeyOf);
                    }
                    saveKeys(Config.KEY_CLEAN_KEEP, linkedHashSet);
                    Toast.makeText(activity, (z ? "清屏时保留：" : "取消保留：") + labelOf(view), 0).show();
                    updatePreviewText();
                    fillPreviewList();
                    return;
                }
                LinkedHashSet linkedHashSet2 = new LinkedHashSet(keys);
                boolean z2 = !linkedHashSet2.contains(strKeyOf);
                if (z2) {
                    linkedHashSet2.add(strKeyOf);
                } else {
                    linkedHashSet2.remove(strKeyOf);
                }
                keys = linkedHashSet2;
                saveKeys(linkedHashSet2);
                restoring = true;
                try {
                    if (z2) {
                        hideNow(view);
                        View view2 = previewBox;
                        if (view2 != null) {
                            view2.setVisibility(8);
                        }
                    } else {
                        unhideNow(view);
                    }
                    restoring = false;
                    HookKit.log(4, "HideCustom: 预览" + (z2 ? "勾选隐藏 " : "取消勾选 ") + strKeyOf);
                    if (z2) {
                        rememberName(strKeyOf, labelOf(view));
                    } else {
                        forgetName(strKeyOf);
                    }
                    Toast.makeText(activity, (z2 ? "已勾选：" : "已取消：") + labelOf(view) + Config.SPONSOR_CODE, 0).show();
                    if (!z2) {
                        restoreStale();
                    }
                    sweepNow();
                    updatePreviewText();
                    highlight(view);
                    fillPreviewList();
                } catch (Throwable th) {
                    restoring = false;
                    throw th;
                }
            }
        } catch (Throwable th2) {
        }
    }

    private static void highlight(View view) {
        try {
            if (previewBox != null && previewRoot != null && view != null) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                int[] iArr2 = new int[2];
                previewRoot.getLocationOnScreen(iArr2);
                previewBox.setLayoutParams(new FrameLayout.LayoutParams(view.getWidth(), view.getHeight()));
                previewBox.setX(iArr[0] - iArr2[0]);
                previewBox.setY(iArr[1] - iArr2[1]);
                previewBox.setVisibility(0);
            }
        } catch (Throwable th) {
        }
    }

    
    public static void onTouchPreview(HookKit.Chain chain) {
        List<Object> listArgs;
        try {
            if (previewOn && picking) {
                Object objThisObject = chain.thisObject();
                if ((objThisObject instanceof Activity) && objThisObject == previewAct && (listArgs = chain.args()) != null && !listArgs.isEmpty()) {
                    Object obj = listArgs.get(0);
                    if (obj instanceof MotionEvent) {
                        MotionEvent motionEvent = (MotionEvent) obj;
                        View view = previewPanel;
                        if (view == null || !insideView(view, motionEvent.getRawX(), motionEvent.getRawY())) {
                            switch (motionEvent.getActionMasked()) {
                                case LogMode.G_MISC /* 0 */:
                                    pickDownOutside = true;
                                    chain.skipWith(Boolean.TRUE);
                                    break;
                                case LogMode.G_ADS /* 1 */:
                                    if (pickDownOutside) {
                                        pickDownOutside = false;
                                        selectAt((Activity) objThisObject, motionEvent.getRawX(), motionEvent.getRawY());
                                        chain.skipWith(Boolean.TRUE);
                                    }
                                    break;
                                case LogMode.G_SCAN /* 2 */:
                                    if (pickDownOutside) {
                                        chain.skipWith(Boolean.TRUE);
                                    }
                                    break;
                                case LogMode.G_CLEAN /* 3 */:
                                    pickDownOutside = false;
                                    break;
                                default:
                                    break;
                            }
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean insideView(View view, float f, float f2) {
        try {
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            float fDp = Ui.dp(view.getContext(), 14.0f);
            int i = iArr[0];
            if (f < i - fDp || f > i + view.getWidth() + fDp) {
                return false;
            }
            int i2 = iArr[1];
            return f2 >= ((float) i2) - fDp && f2 <= ((float) (i2 + view.getHeight())) + fDp;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean mostlyOnScreen(View view) {
        try {
            if (view.getWidth() > 0 && view.getHeight() > 0) {
                Rect rect = new Rect();
                return view.getGlobalVisibleRect(rect) && ((float) rect.width()) >= ((float) view.getWidth()) * 0.4f && ((float) rect.height()) >= ((float) view.getHeight()) * 0.4f;
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isAncestor(View view, View view2) {
        try {
            Object parent = view2.getParent();
            int i = 0;
            while (parent instanceof View) {
                int i2 = i + 1;
                if (i >= 40) {
                    break;
                }
                if (parent == view) {
                    return true;
                }
                parent = ((View) parent).getParent();
                i = i2;
            }
        } catch (Throwable th) {
        }
        return false;
    }

    static String zoneOf(Activity activity, View view) {
        try {
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            int i = activity.getResources().getDisplayMetrics().widthPixels;
            int i2 = activity.getResources().getDisplayMetrics().heightPixels;
            int height = iArr[1] + (view.getHeight() / 2);
            int width = iArr[0] + (view.getWidth() / 2);
            float f = height;
            float f2 = i2;
            if (f < 0.22f * f2) {
                return "顶栏";
            }
            if (f > f2 * 0.78f) {
                return "底栏";
            }
            if (width > i * 0.72f) {
                return "点赞栏";
            }
            return view instanceof TextView ? "文案" : "其它";
        } catch (Throwable th) {
            return "其它";
        }
    }

    private static View thinDivider(Activity activity) {
        View view = new View(activity);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(MAC_TEXT, Math.max(1, Ui.dp(activity, 0.7f)));
        layoutParams.topMargin = Ui.dp(activity, 6.0f);
        layoutParams.bottomMargin = Ui.dp(activity, 6.0f);
        view.setLayoutParams(layoutParams);
        view.setBackgroundColor(-1710614);
        return view;
    }

    private static View buildRow(final Activity activity, final View view, AlertDialog alertDialog, final boolean z, Set<String> set, int i) {
        LinearLayout linearLayout = new LinearLayout(activity);
        boolean z2 = false;
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(1);
        linearLayout2.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(Ui.text(activity, labelOf(view, zoneOf(activity, view), i), 15.5f, -15658732));
        TextView textViewText = Ui.text(activity, describe(activity, view), 12.5f, -7434605);
        textViewText.setPadding(0, Ui.dp(activity, 2.0f), 0, 0);
        linearLayout2.addView(textViewText);
        linearLayout.addView(linearLayout2);
        final String strRuleKey = ruleKey(activity, view);
        Ui.IosSwitch iosSwitch = Ui.iosSwitch(activity);
        if (strRuleKey != null && set.contains(strRuleKey)) {
            z2 = true;
        }
        iosSwitch.setChecked(z2);
        iosSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hgdj.mod.HideCustom.6
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                try {
                    if (strRuleKey == null) {
                        Toast.makeText(activity, "这个控件没有 id/文字，无法记住", 0).show();
                        return;
                    }
                    LinkedHashSet linkedHashSet = new LinkedHashSet(z ? HideCustom.loadKeys(Config.KEY_CLEAN_KEEP) : HideCustom.keys);
                    if (z3) {
                        linkedHashSet.add(strRuleKey);
                    } else {
                        linkedHashSet.remove(strRuleKey);
                    }
                    if (!z) {
                        Set unused = HideCustom.keys = linkedHashSet;
                        HideCustom.saveKeys(linkedHashSet);
                        boolean unused2 = HideCustom.restoring = true;
                        try {
                            if (z3) {
                                HideCustom.hideNow(view);
                            } else {
                                HideCustom.unhideNow(view);
                            }
                            boolean unused3 = HideCustom.restoring = false;
                            if (z3) {
                                HideCustom.rememberName(strRuleKey, HideCustom.labelOf(view));
                            } else {
                                HideCustom.forgetName(strRuleKey);
                            }
                            if (!z3) {
                                HideCustom.restoreStale();
                            }
                            Toast.makeText(activity, (z3 ? "已隐藏 " : "已恢复 ") + HideCustom.labelOf(view), 0).show();
                        } catch (Throwable th) {
                            boolean unused4 = HideCustom.restoring = false;
                            throw th;
                        }
                    } else {
                        HideCustom.saveKeys(Config.KEY_CLEAN_KEEP, linkedHashSet);
                        Toast.makeText(activity, (z3 ? "清屏时保留 " : "不再保留 ") + HideCustom.labelOf(view) + "（下次清屏生效）", 0).show();
                    }
                } catch (Throwable th2) {
                    HookKit.log(4, "HideCustom: 应用失败 " + th2);
                }
            }
        });
        linearLayout.addView(iosSwitch);
        return linearLayout;
    }

    private static List<View> collect(Activity activity) {
        int i;
        int i2;
        View viewDecorOf;
        ArrayList arrayList = new ArrayList();
        try {
            Activity activity2 = (top == null || top.isFinishing()) ? activity : top;
            Activity activity3 = activity2 == null ? activity : activity2;
            int iMax = Math.max(1, Ui.dp(activity3 != null ? activity3 : previewAct, 12.0f));
            View viewDecorOf2 = decorOf(activity3);
            if (viewDecorOf2 == null) {
                i = 0;
                i2 = 0;
            } else {
                int[] iArr = {0};
                walkCollect(viewDecorOf2, arrayList, 0, iArr, iMax, viewDecorOf2.getWidth(), viewDecorOf2.getHeight());
                int i3 = iArr[0] + 0;
                i2 = 1;
                i = i3;
            }
            if (arrayList.isEmpty() && activity != null && activity != activity3 && !activity.isFinishing() && (viewDecorOf = decorOf(activity)) != null && viewDecorOf != viewDecorOf2) {
                int[] iArr2 = {0};
                walkCollect(viewDecorOf, arrayList, 0, iArr2, iMax, viewDecorOf.getWidth(), viewDecorOf.getHeight());
                i2++;
                i += iArr2[0];
            }
            if (arrayList.isEmpty()) {
                for (View view : windowRoots()) {
                    if (view != null && view != previewRoot && view != viewDecorOf2) {
                        int[] iArr3 = {0};
                        walkCollect(view, arrayList, 0, iArr3, iMax, view.getWidth(), view.getHeight());
                        i2++;
                        i += iArr3[0];
                        if (!arrayList.isEmpty()) {
                            break;
                        }
                    }
                }
            }
            if (arrayList.isEmpty()) {
                HookKit.log(4, "HideCustom: 预览没扫到控件（扫了 " + i2 + " 个窗口 / " + i + " 个节点）—— 页面可能还在加载或被别的页面盖住，点「刷新控件」再试");
            }
        } catch (Throwable th) {
        }
        sortByScreenPos(arrayList);
        return arrayList;
    }

    private static View decorOf(Activity activity) {
        if (activity != null) {
            try {
                if (!activity.isFinishing()) {
                    return activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                }
            } catch (Throwable th) {
                return null;
            }
        }
        return null;
    }

    private static List<View> windowRoots() {
        ArrayList arrayList = new ArrayList();
        try {
            Class<?> cls = Class.forName("android.view.WindowManagerGlobal");
            Object objInvoke = cls.getMethod("getRootViews", new Class[0]).invoke(cls.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]), new Object[0]);
            if (objInvoke instanceof List) {
                for (Object obj : (List) objInvoke) {
                    if (obj instanceof View) {
                        arrayList.add((View) obj);
                    }
                }
            }
        } catch (Throwable th) {
        }
        Collections.reverse(arrayList);
        return arrayList;
    }

    private static void sortByScreenPos(List<View> list) {
        try {
            final IdentityHashMap identityHashMap = new IdentityHashMap();
            for (View view : list) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                identityHashMap.put(view, iArr);
            }
            Collections.sort(list, new Comparator<View>() { // from class: com.hgdj.mod.HideCustom.7
                @Override // java.util.Comparator
                public int compare(View view2, View view3) {
                    int[] iArr2 = (int[]) identityHashMap.get(view2);
                    int[] iArr3 = (int[]) identityHashMap.get(view3);
                    if (iArr2 == null || iArr3 == null) {
                        return 0;
                    }
                    int i = iArr2[1];
                    int i2 = iArr3[1];
                    if (i != i2) {
                        if (i < i2) {
                            return HideCustom.MAC_TEXT;
                        }
                        return 1;
                    }
                    int i3 = iArr2[0];
                    int i4 = iArr3[0];
                    if (i3 == i4) {
                        return 0;
                    }
                    if (i3 < i4) {
                        return HideCustom.MAC_TEXT;
                    }
                    return 1;
                }
            });
        } catch (Throwable th) {
        }
    }

    
    private static void walkCollect(View view, List<View> list, int i, int[] iArr, int i2, int i3, int i4) {
        boolean z;
        if (view == null || i > 40) {
            return;
        }
        try {
            if (iArr[0] < 1500 && list.size() < MAX_ROWS) {
                iArr[0] = iArr[0] + 1;
                if (view.getTag(OVERLAY_TAG) != null) {
                    return;
                }
                boolean zIsHiddenByUs = isHiddenByUs(view);
                if (zIsHiddenByUs || (view.getVisibility() == 0 && mostlyOnScreen(view))) {
                    int width = view.getWidth();
                    int height = view.getHeight();
                    boolean z2 = i3 <= 0 || i4 <= 0 || (width <= i3 && height <= i4);
                    if (i3 <= 0 || i4 <= 0) {
                        z = zIsHiddenByUs;
                    } else {
                        z = zIsHiddenByUs;
                        boolean z3 = ((long) width) * ((long) height) >= ((((long) i3) * ((long) i4)) * 9) / 10;
                        if (!z2 && !z3 && width >= i2 && height >= i2 && keyForPick(view) != null) {
                            list.add(view);
                        }
                    }
                    if (!z2) {
                    }
                } else {
                    z = zIsHiddenByUs;
                }
                if (!z && (view instanceof ViewGroup)) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    int childCount = viewGroup.getChildCount();
                    for (int i5 = 0; i5 < childCount; i5++) {
                        walkCollect(viewGroup.getChildAt(i5), list, i + 1, iArr, i2, i3, i4);
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static String keyForPick(View view) {
        try {
            String strKeyOf = keyOf(view);
            if (strKeyOf != null) {
                return strKeyOf;
            }
            String strStructKey = structKey(view);
            if (strStructKey == null || !strStructKey.startsWith("tree:id:")) {
                return null;
            }
            return strStructKey;
        } catch (Throwable th) {
            return null;
        }
    }
}
