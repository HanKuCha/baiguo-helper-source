package com.hgdj.mod;

import android.app.Activity;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import java.util.List;


public class HideStatusBar {
    private static final int CHECK_IDLE_AFTER = 5;
    private static final long CHECK_IDLE_MS = 4000;
    private static final long CHECK_MS = 1000;
    private static final int HIDE_FLAGS = 5380;
    public static final String NAME = "HideStatusBar";
    private static volatile Activity act;
    private static volatile boolean inPlay;
    private static volatile int reHidden;
    private static volatile int sBlockBandPx;
    private static volatile int sCheckQuiet;
    private static volatile boolean sTopSwipe;
    private static volatile boolean selfSet;
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static volatile float sTopDownY = -1.0f;

    private static void boostCheck() {
        sCheckQuiet = 0;
    }

    public static void install(ClassLoader classLoader) {
        installPlayerLifecycle(classLoader);
        installStatusBarHolder(classLoader);
        installHeightZero(classLoader);
        installTopSwipeBlock(classLoader);
    }

    private static void installPlayerLifecycle(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity");
        if (clsLoadClass == null) {
            HookKit.log("HideStatusBar: ShortSeriesActivity not found");
            return;
        }
        HookKit.hookBefore(clsLoadClass, "onCreate", new HookKit.Before() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda4
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                HideStatusBar.lambda$installPlayerLifecycle$0(chain);
            }
        });
        HookKit.hookAfter(clsLoadClass, "onCreate", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda5
            @Override // com.hgdj.mod.HookKit.After
            public final void call(Object obj, Object obj2, List list) {
                HideStatusBar.doPlayCreate((Activity) obj);
            }
        });
        HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda6
            @Override // com.hgdj.mod.HookKit.After
            public final void call(Object obj, Object obj2, List list) {
                HideStatusBar.doPlayEnter((Activity) obj);
            }
        });
        HookKit.hookAfter(clsLoadClass, "onWindowFocusChanged", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda7
            @Override // com.hgdj.mod.HookKit.After
            public final void call(Object obj, Object obj2, List list) {
                HideStatusBar.lambda$installPlayerLifecycle$3(obj, obj2, list);
            }
        });
        HookKit.hookAfter(clsLoadClass, "onPause", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda8
            @Override // com.hgdj.mod.HookKit.After
            public final void call(Object obj, Object obj2, List list) {
                HideStatusBar.doPlayLeave();
            }
        });
        HookKit.hookAfter(clsLoadClass, "onDestroy", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda9
            @Override // com.hgdj.mod.HookKit.After
            public final void call(Object obj, Object obj2, List list) {
                HideStatusBar.doPlayLeave();
            }
        });
        HookKit.log("HideStatusBar: loaded v5.0（进页面隐藏 / 离开恢复，不做暂停恢复）| 模块 4.9 -> " + clsLoadClass);
    }

    static /* synthetic */ void lambda$installPlayerLifecycle$0(HookKit.Chain chain) {
        inPlay = true;
        Object objThisObject = chain.thisObject();
        if (objThisObject instanceof Activity) {
            act = (Activity) objThisObject;
        }
    }

    static /* synthetic */ void lambda$installPlayerLifecycle$3(Object obj, Object obj2, List list) {
        boolean z = false;
        if (list != null && list.size() > 0 && Boolean.TRUE.equals(list.get(0))) {
            z = true;
        }
        if (z) {
            doPlayEnter((Activity) obj);
        }
    }

    
    public static void doPlayEnter(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            inPlay = true;
            act = activity;
            boostCheck();
            hideBar(activity);
        } catch (Throwable th) {
        }
    }

    
    public static void doPlayCreate(Activity activity) {
        if (activity == null) {
            return;
        }
        doPlayEnter(activity);
        try {
            View decorView = activity.getWindow().getDecorView();
            decorView.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    HideStatusBar.hideBarNow();
                }
            }, 300L);
            decorView.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    HideStatusBar.hideBarNow();
                }
            }, CHECK_MS);
            decorView.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    HideStatusBar.hideBarNow();
                }
            }, 2500L);
        } catch (Throwable th) {
        }
        scheduleCheck();
    }

    
    public static void hideBarNow() {
        try {
            if (!inPlay || act == null) {
                return;
            }
            hideBar(act);
        } catch (Throwable th) {
        }
    }

    
    public static void doPlayLeave() {
        try {
            inPlay = false;
            showBar(act);
        } catch (Throwable th) {
        }
    }

    private static void installStatusBarHolder(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.view.View");
            if (clsLoadClass == null) {
                return;
            }
            HookKit.hookAfter(clsLoadClass, "onSystemUiVisibilityChange", new HookKit.After() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda10
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    HideStatusBar.onSysUiChanged(obj);
                }
            });
            HookKit.log("HideStatusBar: 状态栏兜底已装（点亮后自动收回，不跟宿主抢）");
        } catch (Throwable th) {
            HookKit.log("HideStatusBar: 状态栏兜底安装失败 " + th);
        }
    }

    
    public static void onSysUiChanged(Object obj) {
        View viewDecorOf;
        try {
            if (!inPlay || selfSet || (viewDecorOf = decorOf(obj)) == null || !statusBarShown(viewDecorOf)) {
                return;
            }
            int i = reHidden;
            reHidden = i + 1;
            if (i == 0) {
                HookKit.log("HideStatusBar: 检测到状态栏又露出来 → 收回（进页面后正常）");
            }
            applyHideFlags(viewDecorOf);
        } catch (Throwable th) {
        }
    }

    private static void installHeightZero(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.base.ui.util.StatusBarUtil");
            if (clsLoadClass == null) {
                HookKit.log("HideStatusBar: 未找到 StatusBarUtil，布局留白无法归零");
            } else {
                HookKit.log("HideStatusBar: 状态栏高度归零已装 x" + HookKit.hookAllByName(clsLoadClass, "getStatusHeight", new HookKit.Before() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HideStatusBar.lambda$installHeightZero$7(chain);
                    }
                }) + "（播放页内不留白、不跳）");
            }
        } catch (Throwable th) {
            HookKit.log("HideStatusBar: 状态栏高度归零安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$installHeightZero$7(HookKit.Chain chain) {
        if (inPlay) {
            chain.skipWith(0);
        }
    }

    private static boolean isTopTouch(MotionEvent motionEvent, Activity activity) {
        try {
            int i = sBlockBandPx;
            if (i <= 0) {
                i = (int) (activity.getResources().getDisplayMetrics().density * 160.0f);
                sBlockBandPx = i;
            }
            return motionEvent.getRawY() < ((float) i);
        } catch (Throwable th) {
            return false;
        }
    }

    private static void installTopSwipeBlock(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity");
            if (clsLoadClass != null) {
                HookKit.hookBefore(clsLoadClass, "dispatchTouchEvent", new HookKit.Before() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda11
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HideStatusBar.lambda$installTopSwipeBlock$8(chain);
                    }
                });
            }
        } catch (Throwable th) {
            HookKit.log("HideStatusBar: 顶部拦截·Activity 失败 " + th);
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "androidx.recyclerview.widget.RecyclerView");
            if (clsLoadClass2 != null) {
                HookKit.hookBefore(clsLoadClass2, "onInterceptTouchEvent", new HookKit.Before() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda12
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HideStatusBar.lambda$installTopSwipeBlock$9(chain);
                    }
                });
            }
        } catch (Throwable th2) {
        }
        try {
            Class<?> clsLoadClass3 = HookKit.loadClass(classLoader, "androidx.viewpager2.widget.ViewPager2");
            if (clsLoadClass3 != null) {
                HookKit.hookBefore(clsLoadClass3, "onTouchEvent", new HookKit.Before() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda13
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HideStatusBar.lambda$installTopSwipeBlock$10(chain);
                    }
                });
            }
        } catch (Throwable th3) {
        }
        HookKit.log("HideStatusBar: 顶部下滑手势拦截已装（Activity + RecyclerView + ViewPager2，仅拦下拉放行点击）");
    }

    static /* synthetic */ void lambda$installTopSwipeBlock$8(HookKit.Chain chain) {
        if (inPlay) {
            skipIfTopTouch(chain);
        }
    }

    static /* synthetic */ void lambda$installTopSwipeBlock$9(HookKit.Chain chain) {
        if (inPlay) {
            skipIfTopTouch(chain);
        }
    }

    static /* synthetic */ void lambda$installTopSwipeBlock$10(HookKit.Chain chain) {
        if (inPlay) {
            skipIfTopTouch(chain);
        }
    }

    private static void skipIfTopTouch(HookKit.Chain chain) {
        try {
            Object obj = (chain.args() == null || chain.args().isEmpty()) ? null : chain.args().get(0);
            if (obj instanceof MotionEvent) {
                MotionEvent motionEvent = (MotionEvent) obj;
                Object objThisObject = chain.thisObject();
                Activity activity = act;
                if (activity == null) {
                    return;
                }
                switch (motionEvent.getActionMasked()) {
                    case LogMode.G_MISC /* 0 */:
                        sTopSwipe = false;
                        sTopDownY = isTopTouch(motionEvent, activity) ? motionEvent.getRawY() : -1.0f;
                        break;
                    case LogMode.G_ADS /* 1 */:
                    case LogMode.G_CLEAN /* 3 */:
                        if (sTopSwipe) {
                            chain.skipWith(Boolean.TRUE);
                        }
                        sTopDownY = -1.0f;
                        sTopSwipe = false;
                        break;
                    case LogMode.G_SCAN /* 2 */:
                        if (sTopDownY >= 0.0f && motionEvent.getRawY() - sTopDownY > activity.getResources().getDisplayMetrics().density * 30.0f) {
                            sTopSwipe = true;
                            cancelPressOn(objThisObject);
                            chain.skipWith(Boolean.TRUE);
                            break;
                        }
                        break;
                    default:
                        break;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static void cancelPressOn(Object obj) {
        try {
            if (obj instanceof View) {
                View view = (View) obj;
                view.cancelLongPress();
                if (view.isPressed()) {
                    MotionEvent motionEventObtain = MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), 3, 0.0f, 0.0f, 0);
                    try {
                        view.dispatchTouchEvent(motionEventObtain);
                    } finally {
                        motionEventObtain.recycle();
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    private static View decorOf(Object obj) {
        View decorView;
        try {
            if (!(obj instanceof View)) {
                return null;
            }
            View view = (View) obj;
            Activity activity = act;
            if (activity != null && view.getRootView() == (decorView = activity.getWindow().getDecorView())) {
                return decorView;
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    private static void applyHideFlags(View view) {
        try {
            if ((view.getSystemUiVisibility() & HIDE_FLAGS) != HIDE_FLAGS) {
                selfSet = true;
                view.setSystemUiVisibility(HIDE_FLAGS);
            } else {
                selfSet = false;
                return;
            }
        } catch (Throwable th) {
        }
        selfSet = false;
    }

    private static boolean statusBarShown(View view) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                return Insets30.statusBarShown(view);
            }
        } catch (Throwable th) {
        }
        try {
            return (view.getSystemUiVisibility() & 4) == 0;
        } catch (Throwable th2) {
            return false;
        }
    }

    private static final class Insets30 {
        private Insets30() {
        }

        static boolean statusBarShown(View view) {
            try {
                WindowInsets rootWindowInsets = view.getRootWindowInsets();
                return rootWindowInsets != null && rootWindowInsets.isVisible(WindowInsets.Type.statusBars());
            } catch (Throwable th) {
                return false;
            }
        }
    }

    private static void scheduleCheck() {
        H.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                HideStatusBar.checkOnce();
            }
        }, sCheckQuiet > 5 ? CHECK_IDLE_MS : CHECK_MS);
    }

    
    public static void checkOnce() {
        try {
            if (inPlay) {
                Activity activity = act;
                if (activity != null && statusBarShown(activity.getWindow().getDecorView())) {
                    boostCheck();
                    hideBar(activity);
                } else if (sCheckQuiet <= 5) {
                    sCheckQuiet++;
                }
            }
        } catch (Throwable th) {
        }
        if (inPlay) {
            scheduleCheck();
        }
    }

    private static void hideBar(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            View decorView = activity.getWindow().getDecorView();
            applyHideFlags(decorView);
            decorView.postDelayed(new Runnable() { // from class: com.hgdj.mod.HideStatusBar$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    HideStatusBar.raiseOurPreview();
                }
            }, 120L);
        } catch (Throwable th) {
        }
    }

    
    public static void raiseOurPreview() {
        try {
            HideCustom.raisePreview();
        } catch (Throwable th) {
        }
    }

    private static void showBar(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            selfSet = true;
            activity.getWindow().getDecorView().setSystemUiVisibility(0);
        } catch (Throwable th) {
        }
        selfSet = false;
    }
}
