package com.hgdj.mod;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.ArrayMap;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;


public class CleanScreen {
    private static final int BLOCK_LOG_MAX = 8;
    private static final String CENTER_CLS = "wp4.e";
    private static Class<?> CENTER_CLS_OBJ = null;
    private static final int CLEAN_TAG = 2112883390;
    private static Class<?> CTLV_CLS = null;
    private static final String DANMAKU_CLS = "com.ixigua.common.meteor.view.DanmakuView";
    private static Class<?> DANMAKU_CLS_OBJ = null;
    private static final long DOUBLE_TAP_WINDOW_MS = 600;
    private static final int MAX_NODES = 1500;
    public static final String NAME = "CleanScreen";
    private static Class<?> RV_CLS = null;
    private static final int SLICE = 200;
    private static final int TIP_LOG_MAX = 4;
    public static final String VERSION = "4.9";
    private static Class<?> VGDL_CLS;
    private static Class<?> VP2_CLS;
    private static Class<?> VP_CLS;
    private static Class<?> V_CLS;
    private static volatile Activity act;
    private static int blockedLogged;
    private static volatile boolean cbusy;
    private static int ci;
    private static volatile boolean cleaning;
    private static Set<View> cp;
    private static List<View> cq;
    private static int cvisited;
    private static volatile long dblAt;
    private static View decor;
    private static volatile boolean gateInstalled;
    private static List<View> hidden;
    private static long lastSweep;
    private static List<Integer> orig;
    private static boolean recheckPending;
    private static String sDanmakuName;
    private static int tipLogged;
    private static int vids;
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static final ViewTreeObserver.OnGlobalLayoutListener GL_LISTENER = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda1
        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public final void onGlobalLayout() {
            CleanScreen.onLayoutChanged();
        }
    };
    private static volatile boolean keepDanmakuNow = true;
    private static volatile Set<String> keepKeysNow = new HashSet();
    private static volatile boolean keepPlayBtnNow = true;
    private static volatile boolean keepSpeedTipNow = true;
    private static final String[] SPEED_TIP_TEXTS = {"快进中", "锁定倍速", "退出倍速"};

    static boolean isCleaningNow() {
        return cleaning;
    }

    private CleanScreen() {
    }

    public static void install(ClassLoader classLoader) {
        initClassCache(classLoader);
        hookActivity(classLoader);
        installVisibilityGate(classLoader);
        int iBindDoubleTap = bindDoubleTap(classLoader);
        H.postDelayed(new CleanScreen$$ExternalSyntheticLambda8(), 4000L);
        HookKit.log(3, "CleanScreen: loaded v4.9, doubleTap hooks=" + iBindDoubleTap);
    }

    private static void initClassCache(ClassLoader classLoader) {
        V_CLS = HookKit.loadClass(classLoader, "android.view.View");
        VGDL_CLS = HookKit.loadClass(classLoader, "com.dragon.read.component.shortvideo.impl.shortserieslayer.speed.VideoGestureDetectLayout");
        CTLV_CLS = HookKit.loadClass(classLoader, "com.dragon.read.component.shortvideo.impl.view.ContainerTouchListenView");
        String str = CENTER_CLS;
        try {
            String strPick = ClassScanner.pick("clean.center", CENTER_CLS);
            if (strPick != null && !strPick.isEmpty()) {
                str = strPick;
            }
        } catch (Throwable th) {
        }
        CENTER_CLS_OBJ = loadViewClassOnly(classLoader, str);
        String strDanmakuClassName = danmakuClassName();
        sDanmakuName = strDanmakuClassName;
        DANMAKU_CLS_OBJ = HookKit.loadClass(classLoader, strDanmakuClassName);
        HookKit.log(3, "CleanScreen: 弹幕类 " + sDanmakuName + (DANMAKU_CLS_OBJ == null ? "（类加载失败，改用类名比较判断）" : "（可用「清屏保留弹幕」单独放行）"));
        RV_CLS = HookKit.loadClass(classLoader, "androidx.recyclerview.widget.RecyclerView");
        VP2_CLS = HookKit.loadClass(classLoader, "androidx.viewpager2.widget.ViewPager2");
        VP_CLS = HookKit.loadClass(classLoader, "androidx.viewpager.widget.ViewPager");
    }

    private static String danmakuClassName() {
        try {
            String str = ClassScanner.get("clean.danmaku");
            return (str == null || str.isEmpty() || "-".equals(str)) ? DANMAKU_CLS : str;
        } catch (Throwable th) {
            return DANMAKU_CLS;
        }
    }

    private static Class<?> loadViewClassOnly(ClassLoader classLoader, String str) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
            if (clsLoadClass == null) {
                return null;
            }
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "android.view.View");
            if (clsLoadClass2 != null && clsLoadClass2.isAssignableFrom(clsLoadClass)) {
                return clsLoadClass;
            }
            HookKit.log(3, "CleanScreen: " + str + " 不是 View 子类（跨版本混淆名漂移），忽略");
        } catch (Throwable th) {
        }
        return null;
    }

    private static boolean isScrollParent(View view) {
        try {
            Class<?> cls = RV_CLS;
            if (cls != null && cls.isInstance(view)) {
                return true;
            }
            Class<?> cls2 = VP2_CLS;
            if (cls2 != null && cls2.isInstance(view)) {
                return true;
            }
            Class<?> cls3 = VP_CLS;
            return cls3 != null && cls3.isInstance(view);
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean keepView(View view) {
        try {
            if (V_CLS != null && view.getClass() == V_CLS) {
                return true;
            }
            Class<?> cls = VGDL_CLS;
            if (cls != null && cls.isInstance(view)) {
                return true;
            }
            Class<?> cls2 = CTLV_CLS;
            if (cls2 == null || !cls2.isInstance(view)) {
                return CENTER_CLS_OBJ != null && view.getClass() == CENTER_CLS_OBJ;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isKeepCore(View view) {
        try {
            Class<?> cls = VGDL_CLS;
            if (cls != null && cls.isInstance(view)) {
                return true;
            }
            Class<?> cls2 = CTLV_CLS;
            if (cls2 == null || !cls2.isInstance(view)) {
                return keepPlayBtnNow && CENTER_CLS_OBJ != null && view.getClass() == CENTER_CLS_OBJ;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isDanmaku(View view) {
        if (!keepDanmakuNow || view == null) {
            return false;
        }
        try {
            Class<?> cls = DANMAKU_CLS_OBJ;
            if (cls != null && cls.isInstance(view)) {
                return true;
            }
            if (sDanmakuName != null) {
                Class<?> superclass = view.getClass();
                int i = 0;
                while (superclass != null) {
                    int i2 = i + 1;
                    if (i >= 12) {
                        break;
                    }
                    if (sDanmakuName.equals(superclass.getName())) {
                        return true;
                    }
                    superclass = superclass.getSuperclass();
                    i = i2;
                }
            }
            return view.getClass().getName().endsWith("DanmakuView");
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isClickableIcon(View view) {
        if (view != null) {
            try {
                if (view.isClickable()) {
                    if ((view instanceof ImageView) || (view instanceof ImageButton) || (view instanceof Button)) {
                        return true;
                    }
                }
            } catch (Throwable th) {
            }
            return false;
        }
        return false;
    }

    private static void protectCenterAround(Set<View> set, View view, View view2) {
        try {
            ViewParent parent = view.getParent();
            if (parent instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) parent;
                int width = view.getWidth();
                int height = view.getHeight();
                int childCount = viewGroup.getChildCount();
                for (int i = 0; i < childCount; i++) {
                    View childAt = viewGroup.getChildAt(i);
                    if (childAt != null && childAt != view && (childAt instanceof ViewGroup)) {
                        ViewGroup viewGroup2 = (ViewGroup) childAt;
                        if (!isScrollParent(viewGroup2) && width > 0 && height > 0 && viewGroup2.getWidth() >= width * 0.6f && viewGroup2.getHeight() >= height * 0.6f && containsClickableIcon(viewGroup2, 0)) {
                            addChain(set, childAt, view2);
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean containsClickableIcon(ViewGroup viewGroup, int i) {
        if (i > 6) {
            return false;
        }
        try {
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                View childAt = viewGroup.getChildAt(i2);
                if (childAt != null) {
                    if (isClickableIcon(childAt)) {
                        return true;
                    }
                    if ((childAt instanceof ViewGroup) && containsClickableIcon((ViewGroup) childAt, i + 1)) {
                        return true;
                    }
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static void addChain(Set<View> set, View view, View view2) {
        int i = 0;
        while (view != null && i < 64) {
            i++;
            try {
                set.add(view);
                if (view != view2) {
                    Object parent = view.getParent();
                    if (parent instanceof View) {
                        view = (View) parent;
                    } else {
                        return;
                    }
                } else {
                    return;
                }
            } catch (Throwable th) {
                return;
            }
        }
    }

    private static boolean inProtect(Set<View> set, View view) {
        try {
            return set.contains(view);
        } catch (Throwable th) {
            return false;
        }
    }

    private static void installVisibilityGate(ClassLoader classLoader) {
        if (gateInstalled) {
            return;
        }
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.view.View");
            if (clsLoadClass == null) {
                return;
            }
            HookKit.hookBefore(clsLoadClass, "setVisibility", new HookKit.Before() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda10
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    CleanScreen.onVisibilityRequest(chain);
                }
            });
            gateInstalled = true;
            HookKit.log(3, "CleanScreen: 可见性闸门已装（清屏期间宿主点亮的控件当帧按住）");
        } catch (Throwable th) {
            HookKit.log(3, "CleanScreen: 可见性闸门安装失败（功能照常，仅可能闪一下）" + th);
        }
    }

    
    public static void onVisibilityRequest(HookKit.Chain chain) {
        List<Object> listArgs;
        try {
            if (cleaning && (listArgs = chain.args()) != null && !listArgs.isEmpty()) {
                Object obj = listArgs.get(0);
                if ((obj instanceof Integer) && ((Integer) obj).intValue() == 0) {
                    Object objThisObject = chain.thisObject();
                    if (objThisObject instanceof View) {
                        View view = (View) objThisObject;
                        if (inCleanedWindow(view) && !keepWhileCleaning(view)) {
                            if (!isSpeedTip(view) && (!(view instanceof ViewGroup) || !containsSpeedTip(view, 0))) {
                                if ((view instanceof ViewGroup) && (view.getTag(CLEAN_TAG) == null || containsVideoSurface(view, 0))) {
                                    return;
                                }
                                recordHidden(view);
                                forceInvisible(view);
                                logBlocked(view);
                                chain.skip();
                                return;
                            }
                            rescueSpeedTip(view);
                            logRescue(view);
                        }
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean inCleanedWindow(View view) {
        try {
            View decorView = decor;
            if (decorView == null) {
                Activity activity = act != null ? act : topActivity();
                decorView = activity == null ? null : activity.getWindow().getDecorView();
            }
            return decorView != null && view.getRootView() == decorView;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean isKeepListed(View view) {
        try {
            Set<String> set = keepKeysNow;
            if (set != null && !set.isEmpty()) {
                String strKeyOf = HideCustom.keyOf(view);
                if (strKeyOf != null && set.contains(strKeyOf)) {
                    return true;
                }
                Activity activity = act != null ? act : topActivity();
                if (activity != null) {
                    for (String str : set) {
                        if (str != null && str.startsWith("zone:") && str.equals("zone:" + HideCustom.zoneOf(activity, view))) {
                            return true;
                        }
                    }
                }
                return false;
            }
            return false;
        } catch (Throwable th) {
        }
    }

    private static boolean keepWhileCleaning(View view) {
        if (view == null) {
            return true;
        }
        try {
            if (isKeepListed(view) || isDanmaku(view)) {
                return true;
            }
            if ((!keepPlayBtnNow || CENTER_CLS_OBJ == null || view.getClass() != CENTER_CLS_OBJ) && !inProtect(cp, view) && !keepView(view) && !isScrollParent(view) && !(view instanceof SurfaceView) && !(view instanceof TextureView)) {
                Object parent = view.getParent();
                int i = 0;
                while (parent instanceof View) {
                    int i2 = i + 1;
                    if (i >= 64) {
                        break;
                    }
                    View view2 = (View) parent;
                    if (isDanmaku(view2)) {
                        return true;
                    }
                    if ((CENTER_CLS_OBJ != null && view2.getClass() == CENTER_CLS_OBJ) || isScrollParent(view2)) {
                        return true;
                    }
                    if (view2 == decor) {
                        break;
                    }
                    parent = view2.getParent();
                    i = i2;
                }
            }
            return true;
        } catch (Throwable th) {
        }
        return false;
    }

    private static boolean containsVideoSurface(View view, int i) {
        if (i > 4) {
            return false;
        }
        try {
            if (!(view instanceof SurfaceView) && !(view instanceof TextureView)) {
                if (view instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) view;
                    int childCount = viewGroup.getChildCount();
                    for (int i2 = 0; i2 < childCount; i2++) {
                        if (containsVideoSurface(viewGroup.getChildAt(i2), i + 1)) {
                            return true;
                        }
                    }
                }
                return false;
            }
            return true;
        } catch (Throwable th) {
        }
    }

    private static void recordHidden(View view) {
        try {
            if (view.getTag(CLEAN_TAG) == null && hidden != null && orig != null) {
                view.setTag(CLEAN_TAG, Boolean.TRUE);
                hidden.add(view);
                orig.add(0);
            }
        } catch (Throwable th) {
        }
    }

    private static void forceInvisible(View view) {
        try {
            if (view.getVisibility() != 4) {
                view.setVisibility(4);
            }
        } catch (Throwable th) {
        }
    }

    private static void logBlocked(View view) {
        int i = blockedLogged;
        if (i >= BLOCK_LOG_MAX) {
            return;
        }
        blockedLogged = i + 1;
        String str = Config.SPONSOR_CODE;
        try {
            if (view instanceof TextView) {
                str = " text=\"" + ((Object) ((TextView) view).getText()) + "\"";
            }
        } catch (Throwable th) {
        }
        HookKit.log(3, "CleanScreen: 清屏按住 " + view.getClass().getName() + str);
    }

    private static boolean isSpeedTip(View view) {
        if (keepSpeedTipNow) {
            return looksLikeSpeedTip(view);
        }
        return false;
    }

    private static boolean looksLikeSpeedTip(View view) {
        CharSequence text;
        try {
            if (!(view instanceof TextView) || (text = ((TextView) view).getText()) == null) {
                return false;
            }
            String string = text.toString();
            if (string.length() == 0) {
                return false;
            }
            for (String str : SPEED_TIP_TEXTS) {
                if (string.indexOf(str) >= 0) {
                    return true;
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static boolean containsSpeedTip(View view, int i) {
        if (i > 5) {
            return false;
        }
        try {
            if (isSpeedTip(view)) {
                return true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i2 = 0; i2 < childCount; i2++) {
                    if (containsSpeedTip(viewGroup.getChildAt(i2), i + 1)) {
                        return true;
                    }
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }

    private static void rescueSpeedTip(View view) {
        try {
            addChain(cp, view, decor);
            View view2 = view.getParent() instanceof View ? (View) view.getParent() : null;
            int i = 0;
            while (view2 != null) {
                int i2 = i + 1;
                if (i < 64 && view2.getVisibility() != 0) {
                    if (view2.getTag(CLEAN_TAG) != null) {
                        view2.setTag(CLEAN_TAG, null);
                        view2.setVisibility(0);
                    }
                    if (view2 != decor) {
                        Object parent = view2.getParent();
                        view2 = parent instanceof View ? (View) parent : null;
                        i = i2;
                    } else {
                        return;
                    }
                }
                return;
            }
        } catch (Throwable th) {
        }
    }

    private static void logRescue(View view) {
        int i = tipLogged;
        if (i >= 4) {
            return;
        }
        tipLogged = i + 1;
        String str = Config.SPONSOR_CODE;
        try {
            if (view instanceof TextView) {
                str = " text=\"" + ((Object) ((TextView) view).getText()) + "\"";
            }
        } catch (Throwable th) {
        }
        HookKit.log(3, "CleanScreen: 长按倍速提示放行（白名单）" + str + " @ " + view.getClass().getName());
    }

    private static Set<View> buildProtect(View view) {
        HashSet hashSet = new HashSet();
        int i = 0;
        try {
            if (view == null) {
                vids = 0;
                return hashSet;
            }
            ArrayList arrayList = new ArrayList();
            arrayList.add(view);
            int i2 = 0;
            int i3 = 0;
            int i4 = 0;
            while (i2 < arrayList.size()) {
                try {
                    View view2 = (View) arrayList.get(i2);
                    i2++;
                    i3++;
                    if (i3 > MAX_NODES) {
                        break;
                    }
                    if (isDanmaku(view2)) {
                        addChain(hashSet, view2, view);
                    } else if (isSpeedTip(view2)) {
                        addChain(hashSet, view2, view);
                    } else if (isKeepListed(view2)) {
                        addChain(hashSet, view2, view);
                    } else if ((view2 instanceof SurfaceView) || (view2 instanceof TextureView)) {
                        i4++;
                        addChain(hashSet, view2, view);
                        if (keepPlayBtnNow) {
                            protectCenterAround(hashSet, view2, view);
                        }
                    } else {
                        if (isKeepCore(view2)) {
                            addChain(hashSet, view2, view);
                        }
                        if (view2 instanceof ViewGroup) {
                            ViewGroup viewGroup = (ViewGroup) view2;
                            int childCount = viewGroup.getChildCount();
                            for (int i5 = 0; i5 < childCount; i5++) {
                                View childAt = viewGroup.getChildAt(i5);
                                if (childAt.getVisibility() == 0 || childAt.getTag(CLEAN_TAG) != null) {
                                    arrayList.add(childAt);
                                }
                            }
                        }
                    }
                } catch (Throwable th) {
                    i = i4;
                    i4 = i;
                }
            }
            vids = i4;
            return hashSet;
        } catch (Throwable th2) {
        }
    }

    
    public static void cleanSlice() {
        try {
            List<View> list = cq;
            Set<View> set = cp;
            if (list != null && set != null && hidden != null && orig != null) {
                int i = ci;
                int i2 = cvisited;
                int i3 = 0;
                while (i < list.size() && i3 < SLICE && i2 < MAX_NODES) {
                    View view = list.get(i);
                    i++;
                    i3++;
                    i2++;
                    if (view instanceof ViewGroup) {
                        ViewGroup viewGroup = (ViewGroup) view;
                        boolean zIsScrollParent = isScrollParent(viewGroup);
                        int childCount = viewGroup.getChildCount();
                        for (int i4 = 0; i4 < childCount; i4++) {
                            View childAt = viewGroup.getChildAt(i4);
                            if (childAt != null) {
                                if (isDanmaku(childAt)) {
                                    if (childAt.getTag(CLEAN_TAG) != null) {
                                        childAt.setTag(CLEAN_TAG, null);
                                        if (childAt.getVisibility() == 4) {
                                            childAt.setVisibility(0);
                                        }
                                    }
                                } else if (isKeepListed(childAt)) {
                                    if (childAt.getTag(CLEAN_TAG) != null) {
                                        childAt.setTag(CLEAN_TAG, null);
                                        if (childAt.getVisibility() != 0) {
                                            childAt.setVisibility(0);
                                        }
                                    }
                                } else if (!keepPlayBtnNow || CENTER_CLS_OBJ == null || childAt.getClass() != CENTER_CLS_OBJ) {
                                    if (inProtect(set, childAt)) {
                                        if (childAt.getTag(CLEAN_TAG) != null) {
                                            childAt.setTag(CLEAN_TAG, null);
                                            if (childAt.getVisibility() == 4) {
                                                childAt.setVisibility(0);
                                            }
                                        }
                                        if (childAt.getVisibility() == 0) {
                                            list.add(childAt);
                                        }
                                    } else if (!zIsScrollParent && !keepView(childAt)) {
                                        if (isSpeedTip(childAt)) {
                                            if (childAt.getTag(CLEAN_TAG) != null) {
                                                childAt.setTag(CLEAN_TAG, null);
                                                if (childAt.getVisibility() != 0) {
                                                    childAt.setVisibility(0);
                                                }
                                            }
                                        } else if (childAt.getVisibility() == 0) {
                                            if (childAt.getTag(CLEAN_TAG) == null) {
                                                childAt.setTag(CLEAN_TAG, Boolean.TRUE);
                                                hidden.add(childAt);
                                                orig.add(0);
                                            }
                                            childAt.setVisibility(4);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                ci = i;
                cvisited = i2;
                if (i < list.size() && i2 < MAX_NODES) {
                    H.post(new CleanScreen$$ExternalSyntheticLambda7());
                } else {
                    cbusy = false;
                }
                return;
            }
            cbusy = false;
        } catch (Throwable th) {
            cbusy = false;
            HookKit.log(3, "CleanScreen: slice err " + th);
        }
    }

    private static boolean startCleanPass(View view, boolean z) {
        if (view == null) {
            return false;
        }
        if (z) {
            try {
                hidden = new ArrayList();
                orig = new ArrayList();
            } catch (Throwable th) {
                HookKit.log(3, "CleanScreen: startCleanPass err " + th);
                return false;
            }
        }
        Set<View> setBuildProtect = buildProtect(view);
        if (vids == 0) {
            return false;
        }
        cp = setBuildProtect;
        ArrayList arrayList = new ArrayList();
        cq = arrayList;
        arrayList.add(view);
        ci = 0;
        cvisited = 0;
        if (!cbusy) {
            cbusy = true;
            H.post(new CleanScreen$$ExternalSyntheticLambda7());
        }
        return true;
    }

    private static void restoreAll() {
        try {
            List<View> list = hidden;
            if (list != null && orig != null) {
                int size = list.size();
                for (int i = 0; i < size; i++) {
                    try {
                        View view = hidden.get(i);
                        view.setVisibility(orig.get(i).intValue());
                        try {
                            view.setTag(CLEAN_TAG, null);
                        } catch (Throwable th) {
                        }
                    } catch (Throwable th2) {
                    }
                }
                hidden.clear();
                orig.clear();
            }
        } catch (Throwable th3) {
        }
        try {
            Activity activity = act != null ? act : topActivity();
            if (activity != null) {
                sweepRestore(activity.getWindow().getDecorView(), 0);
            }
        } catch (Throwable th4) {
        }
    }

    private static void sweepRestore(View view, int i) {
        if (view == null || i > 40) {
            return;
        }
        try {
            if (view.getTag(CLEAN_TAG) != null) {
                view.setTag(CLEAN_TAG, null);
                view.setVisibility(0);
            }
        } catch (Throwable th) {
        }
        try {
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i2 = 0; i2 < childCount; i2++) {
                    sweepRestore(viewGroup.getChildAt(i2), i + 1);
                }
            }
        } catch (Throwable th2) {
        }
    }

    
    public static void doRestore() {
        cbusy = false;
        cq = null;
        cleaning = false;
        restoreAll();
        detachWatcher();
    }

    
    public static void onLayoutChanged() {
        try {
            if (cleaning && !cbusy) {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (jCurrentTimeMillis - lastSweep < 500) {
                    return;
                }
                lastSweep = jCurrentTimeMillis;
                Activity activity = act != null ? act : topActivity();
                if (activity == null) {
                    return;
                }
                startCleanPass(activity.getWindow().getDecorView(), false);
                if (!recheckPending) {
                    recheckPending = true;
                    H.postDelayed(new Runnable() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda9
                        @Override // java.lang.Runnable
                        public final void run() {
                            CleanScreen.recheck();
                        }
                    }, 900L);
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void recheck() {
        try {
            recheckPending = false;
            if (cleaning && !cbusy) {
                Activity activity = act != null ? act : topActivity();
                if (activity == null) {
                    return;
                }
                startCleanPass(activity.getWindow().getDecorView(), false);
            }
        } catch (Throwable th) {
        }
    }

    private static void attachWatcher(View view) {
        if (view == null) {
            return;
        }
        try {
            ViewTreeObserver viewTreeObserver = view.getViewTreeObserver();
            if (viewTreeObserver != null && viewTreeObserver.isAlive()) {
                viewTreeObserver.addOnGlobalLayoutListener(GL_LISTENER);
                decor = view;
            }
        } catch (Throwable th) {
        }
    }

    private static void detachWatcher() {
        try {
            View view = decor;
            if (view == null) {
                return;
            }
            ViewTreeObserver viewTreeObserver = view.getViewTreeObserver();
            if (viewTreeObserver != null && viewTreeObserver.isAlive()) {
                viewTreeObserver.removeOnGlobalLayoutListener(GL_LISTENER);
            }
            decor = null;
        } catch (Throwable th) {
        }
    }

    private static Activity topActivity() {
        Field declaredField;
        try {
            Object objInvoke = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", new Class[0]).invoke(null, new Object[0]);
            if (objInvoke == null) {
                return null;
            }
            try {
                declaredField = objInvoke.getClass().getDeclaredField("mActivities");
            } catch (NoSuchFieldException e) {
                Field[] declaredFields = objInvoke.getClass().getDeclaredFields();
                int length = declaredFields.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        declaredField = null;
                        break;
                    }
                    Field field = declaredFields[i];
                    if (field.getType().getName().contains("ArrayMap")) {
                        declaredField = field;
                        break;
                    }
                    i++;
                }
            }
            if (declaredField == null) {
                return null;
            }
            declaredField.setAccessible(true);
            Object obj = declaredField.get(objInvoke);
            if (obj == null || !(obj instanceof ArrayMap)) {
                return null;
            }
            ArrayMap arrayMap = (ArrayMap) obj;
            Activity activity = null;
            for (int i2 = 0; i2 < arrayMap.size(); i2++) {
                Object objValueAt = arrayMap.valueAt(i2);
                if (objValueAt != null) {
                    Object field2 = readField(objValueAt, "activity");
                    if (field2 instanceof Activity) {
                        try {
                            if (!Boolean.TRUE.equals(field2.getClass().getMethod("isFinishing", new Class[0]).invoke(field2, new Object[0]))) {
                                activity = (Activity) field2;
                            }
                        } catch (Throwable th) {
                        }
                    }
                }
            }
            return activity;
        } catch (Throwable th2) {
            return null;
        }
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

    
    public static void toggle() {
        try {
            if (cleaning) {
                toast("已恢复");
                doRestore();
                return;
            }
            Activity activity = act != null ? act : topActivity();
            if (activity == null) {
                return;
            }
            View decorView = activity.getWindow().getDecorView();
            try {
                keepDanmakuNow = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_DANMAKU, Config.def(Config.KEY_DANMAKU));
            } catch (Throwable th) {
                keepDanmakuNow = true;
            }
            try {
                keepKeysNow = HideCustom.loadKeys(Config.KEY_CLEAN_KEEP);
                keepPlayBtnNow = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_KEEP_PLAYBTN, Config.def(Config.KEY_KEEP_PLAYBTN));
                keepSpeedTipNow = ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_KEEP_SPEEDTIP, Config.def(Config.KEY_KEEP_SPEEDTIP));
                HookKit.log(3, "CleanScreen: 保留白名单 " + keepKeysNow.size() + " 项，播放按钮=" + keepPlayBtnNow + "，长按倍速提示=" + keepSpeedTipNow);
            } catch (Throwable th2) {
                keepKeysNow = new HashSet();
                keepPlayBtnNow = true;
                keepSpeedTipNow = true;
            }
            buildProtect(decorView);
            if (vids == 0) {
                toast("这个页面没有视频");
                return;
            }
            cleaning = true;
            blockedLogged = 0;
            tipLogged = 0;
            startCleanPass(decorView, true);
            attachWatcher(decorView);
            toast("已清屏");
        } catch (Throwable th3) {
            HookKit.log(3, "CleanScreen: toggle err " + th3);
        }
    }

    private static boolean toastEnabled() {
        try {
            return ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_TOAST_ON_LOAD, Config.def(Config.KEY_TOAST_ON_LOAD));
        } catch (Throwable th) {
            return true;
        }
    }

    private static void toast(final String str) {
        if (toastEnabled()) {
            try {
                final Activity activity = act != null ? act : topActivity();
                if (activity == null) {
                    return;
                }
                activity.runOnUiThread(new Runnable() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        Toast.makeText(activity, str, 0).show();
                    }
                });
            } catch (Throwable th) {
            }
        }
    }

    
    public static void onResumed(Activity activity) {
        if (activity != null) {
            act = activity;
        }
    }

    
    public static void onPaused() {
        if (cleaning) {
            H.post(new Runnable() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    CleanScreen.doRestore();
                }
            });
        }
    }

    private static void hookActivity(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.app.Activity");
            if (clsLoadClass != null) {
                HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda3
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        CleanScreen.onResumed(obj instanceof Activity ? (Activity) obj : null);
                    }
                });
                HookKit.hookAfter(clsLoadClass, "onPause", new HookKit.After() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda4
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        CleanScreen.onPaused();
                    }
                });
            }
        } catch (Throwable th) {
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "android.app.Instrumentation");
            if (clsLoadClass2 != null) {
                HookKit.hookAfter(clsLoadClass2, "callActivityOnResume", new HookKit.After() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda5
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        CleanScreen.lambda$hookActivity$3(obj, obj2, list);
                    }
                });
            }
        } catch (Throwable th2) {
        }
    }

    static /* synthetic */ void lambda$hookActivity$3(Object obj, Object obj2, List list) {
        if (list != null && !list.isEmpty() && (list.get(0) instanceof Activity)) {
            onResumed((Activity) list.get(0));
        }
    }

    private static int bindDoubleTap(ClassLoader classLoader) {
        int iBindDoubleTapCls = bindDoubleTapCls(classLoader, CENTER_CLS) + 0 + bindDoubleTapCls(classLoader, "e55.h");
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.view.GestureDetector$OnDoubleTapListener");
            if (clsLoadClass == null) {
                HookKit.log(3, "CleanScreen: 未找到 GestureDetector$OnDoubleTapListener");
            } else {
                List<Class<?>> listFindImplementations = findImplementations(classLoader, clsLoadClass);
                Iterator<Class<?>> it = listFindImplementations.iterator();
                while (it.hasNext()) {
                    iBindDoubleTapCls += bindOnClass(it.next());
                }
                HookKit.log(3, "CleanScreen: 扫描到 OnDoubleTapListener 实现类 " + listFindImplementations.size() + " 个");
            }
        } catch (Throwable th) {
            HookKit.log(3, "CleanScreen: 扫描 OnDoubleTapListener 实现类失败 " + th);
        }
        return iBindDoubleTapCls;
    }

    private static List<Class<?>> findImplementations(ClassLoader classLoader, Class<?> cls) {
        ArrayList arrayList = new ArrayList();
        HashSet hashSet = new HashSet();
        String[] strArr = {"pathList", "dexPathList", "mDexPathList"};
        int i = 0;
        int i2 = 0;
        while (i2 < 3) {
            String str = strArr[i2];
            try {
                Object fieldDeep = getFieldDeep(classLoader, str);
                if (fieldDeep != null) {
                    String[] strArr2 = new String[2];
                    strArr2[i] = "dexElements";
                    strArr2[1] = "mDexElements";
                    int i3 = i;
                    for (int i4 = 2; i3 < i4; i4 = 2) {
                        Object fieldDeep2 = getFieldDeep(fieldDeep, strArr2[i3]);
                        if (fieldDeep2 instanceof Object[]) {
                            Object[] objArr = (Object[]) fieldDeep2;
                            int length = objArr.length;
                            for (int i5 = i; i5 < length; i5++) {
                                Object obj = objArr[i5];
                                if (obj != null) {
                                    Object fieldDeep3 = getFieldDeep(obj, "dexFile");
                                    if (fieldDeep3 == null) {
                                        fieldDeep3 = getFieldDeep(obj, "mDexFile");
                                    }
                                    if (fieldDeep3 != null) {
                                        scanDexFileEntries(fieldDeep3, classLoader, cls, arrayList, hashSet);
                                    }
                                }
                            }
                        }
                        i3++;
                        i = 0;
                    }
                }
            } catch (Throwable th) {
                HookKit.log(3, "CleanScreen: 枚举路径 " + str + " 失败 " + th);
            }
            i2++;
            i = 0;
        }
        if (!arrayList.isEmpty()) {
            return arrayList;
        }
        for (String str2 : candidateApkPaths()) {
            try {
                Class<?> cls2 = Class.forName("dalvik.system.DexFile");
                Class<?>[] clsArr = new Class[1];
                try {
                    clsArr[0] = String.class;
                    Method declaredMethod = cls2.getDeclaredMethod("openDexFile", clsArr);
                    declaredMethod.setAccessible(true);
                    Object objInvoke = declaredMethod.invoke(null, str2);
                    if (objInvoke != null) {
                        scanDexFileEntries(objInvoke, classLoader, cls, arrayList, hashSet);
                    }
                } catch (Throwable th2) {
                }
            } catch (Throwable th3) {
            }
        }
        return arrayList;
    }

    private static void scanDexFileEntries(Object obj, ClassLoader classLoader, Class<?> cls, List<Class<?>> list, Set<String> set) {
        try {
            Object objInvoke = obj.getClass().getMethod("entries", new Class[0]).invoke(obj, new Object[0]);
            try {
                if (objInvoke instanceof Enumeration) {
                    Enumeration enumeration = (Enumeration) objInvoke;
                    while (enumeration.hasMoreElements()) {
                        try {
                            String str = (String) enumeration.nextElement();
                            if (str != null && set.add(str)) {
                                collectIfImpl(classLoader, str, cls, list);
                            }
                        } catch (Throwable th) {
                            return;
                        }
                    }
                }
            } catch (Throwable th2) {
                HookKit.log(3, "CleanScreen: scanDexFileEntries 异常 " + th2);
            }
        } catch (Throwable th3) {
        }
    }

    private static List<String> candidateApkPaths() {
        Object objCallNoArg;
        Object objCallNoArg2;
        ArrayList arrayList = new ArrayList();
        try {
            Object objInvoke = Class.forName("android.app.ActivityThread").getMethod("currentActivityThread", new Class[0]).invoke(null, new Object[0]);
            if (objInvoke == null || (objCallNoArg = callNoArg(objInvoke, "getApplication")) == null || (objCallNoArg2 = callNoArg(objCallNoArg, "getApplicationInfo")) == null) {
                return arrayList;
            }
            String str = (String) getFieldDeep(objCallNoArg2, "sourceDir");
            if (str != null) {
                arrayList.add(str);
            }
            String[] strArr = (String[]) getFieldDeep(objCallNoArg2, "splitSourceDirs");
            if (strArr != null) {
                for (String str2 : strArr) {
                    if (str2 != null) {
                        arrayList.add(str2);
                    }
                }
            }
        } catch (Throwable th) {
            HookKit.log(3, "CleanScreen: 取 apk 路径失败 " + th);
        }
        return arrayList;
    }

    private static Object callNoArg(Object obj, String str) {
        try {
            Method method = obj.getClass().getMethod(str, new Class[0]);
            method.setAccessible(true);
            return method.invoke(obj, new Object[0]);
        } catch (Throwable th) {
            try {
                Method declaredMethod = obj.getClass().getDeclaredMethod(str, new Class[0]);
                declaredMethod.setAccessible(true);
                return declaredMethod.invoke(obj, new Object[0]);
            } catch (Throwable th2) {
                return null;
            }
        }
    }

    private static Object getFieldDeep(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        Class<?> superclass = obj.getClass();
        int i = 0;
        while (superclass != null) {
            int i2 = i + 1;
            if (i >= BLOCK_LOG_MAX) {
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

    private static void collectIfImpl(ClassLoader classLoader, String str, Class<?> cls, List<Class<?>> list) {
        if (str.startsWith("java.") || str.startsWith("javax.") || str.startsWith("sun.") || str.startsWith("dalvik.")) {
            return;
        }
        try {
            Class<?> cls2 = Class.forName(str, false, classLoader);
            if (cls2 == null || cls2.isInterface() || Modifier.isAbstract(cls2.getModifiers())) {
                return;
            }
            try {
                if (cls.isAssignableFrom(cls2)) {
                    list.add(cls2);
                }
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
        }
    }

    private static Object getField(Object obj, String str) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.get(obj);
        } catch (Throwable th) {
            return null;
        }
    }

    private static int bindOnClass(Class<?> cls) {
        int i = 0;
        if (cls == null) {
            return 0;
        }
        try {
            int iHookOneDoubleTap = 0;
            for (Method method : HookKit.declaredMethods(cls)) {
                try {
                    if ("onDoubleTap".equals(method.getName()) && method.getParameterTypes().length == 1 && MotionEvent.class.isAssignableFrom(method.getParameterTypes()[0])) {
                        iHookOneDoubleTap += hookOneDoubleTap(cls, method);
                    }
                } catch (Throwable th) {
                    i = iHookOneDoubleTap;
                    return i;
                }
            }
            return iHookOneDoubleTap;
        } catch (Throwable th2) {
        }
    }

    private static int bindDoubleTapCls(ClassLoader classLoader, String str) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
            if (clsLoadClass == null) {
                return 0;
            }
            int iBindOnClass = bindOnClass(clsLoadClass);
            HookKit.log(3, "CleanScreen: " + str + ".onDoubleTap x" + iBindOnClass);
            return iBindOnClass;
        } catch (Throwable th) {
            HookKit.log(3, "CleanScreen: bindDoubleTap(" + str + ") err " + th);
            return 0;
        }
    }

    private static int hookOneDoubleTap(Class<?> cls, Method method) {
        try {
            method.setAccessible(true);
            HookKit.hookBefore(cls, method.getName(), new HookKit.Before() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda6
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    CleanScreen.lambda$hookOneDoubleTap$4(chain);
                }
            }, true);
            return 1;
        } catch (Throwable th) {
            return 0;
        }
    }

    static /* synthetic */ void lambda$hookOneDoubleTap$4(HookKit.Chain chain) {
        try {
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (jCurrentTimeMillis - dblAt < DOUBLE_TAP_WINDOW_MS) {
                chain.skip();
                return;
            }
            dblAt = jCurrentTimeMillis;
            chain.skip();
            H.post(new Runnable() { // from class: com.hgdj.mod.CleanScreen$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CleanScreen.toggle();
                }
            });
        } catch (Throwable th) {
            chain.skip();
        }
    }

    
    public static void warmupReadyUp() {
        try {
            Activity activity = act != null ? act : topActivity();
            if (activity == null) {
                H.postDelayed(new CleanScreen$$ExternalSyntheticLambda8(), 3000L);
                return;
            }
            View decorView = activity.getWindow().getDecorView();
            hidden = new ArrayList();
            orig = new ArrayList();
            buildProtect(decorView);
            if (vids == 0) {
                H.postDelayed(new CleanScreen$$ExternalSyntheticLambda8(), 3000L);
            } else {
                toast("清屏已就绪：双击画面清屏/恢复");
            }
        } catch (Throwable th) {
        }
    }
}
