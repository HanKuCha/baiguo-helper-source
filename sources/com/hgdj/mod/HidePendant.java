package com.hgdj.mod;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;


public class HidePendant {
    private static final int HIDDEN_MAX = 64;
    private static final int HIDE_TAG_KEY = 2112883388;
    public static final String NAME = "HidePendant";
    private static final long WATCH_MS = 40;
    private static ClassLoader classLoader;
    private static volatile int sHideLog;
    private static volatile boolean watching;
    private static final Handler WATCH_H = new Handler(Looper.getMainLooper());
    private static final List<WeakReference<View>> HIDDEN_REFS = new ArrayList();
    private static final Set<String> BOUND = new HashSet();
    private static final WeakHashMap<Class<?>, List<Field>> SWEEP_CACHE = new WeakHashMap<>();
    private static final Handler RETRY_H = new Handler(Looper.getMainLooper());
    private static final long[] RETRY_DELAYS = {2000, 5000, 10000, 20000, 40000};
    private static volatile boolean wantGift = true;
    private static volatile boolean wantShop = true;
    private static volatile boolean wantGold = true;
    private static final Set<String> sLoggedClass = new HashSet();

    public static synchronized void install(ClassLoader classLoader2) {
        classLoader = classLoader2;
        try {
            Map<String, String> all = ConfigIO.readAll();
            wantGift = ConfigIO.getBoolean(all, Config.KEY_HIDE_GIFT, Config.def(Config.KEY_HIDE_GIFT));
            wantShop = ConfigIO.getBoolean(all, Config.KEY_HIDE_SHOP, Config.def(Config.KEY_HIDE_SHOP));
            wantGold = ConfigIO.getBoolean(all, Config.KEY_HIDE_GOLD, Config.def(Config.KEY_HIDE_GOLD));
        } catch (Throwable th) {
        }
        HookKit.log("HidePendant: 福袋=" + wantGift + " 商城=" + wantShop + " 赚钱=" + wantGold);
        RemoveFeedVideoAds.coreQuiet(NAME, "已装：福袋=" + wantGift + " 商城=" + wantShop + " 赚钱=" + wantGold + " 总开关=" + HideCustom.masterOn());
        bindAll();
        for (long j : RETRY_DELAYS) {
            RETRY_H.postDelayed(new Runnable() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    HidePendant.retryBindings();
                }
            }, j);
        }
    }

    private static synchronized void bindAll() {
        if (wantGift) {
            try {
                bindGB6();
            } catch (Throwable th) {
            }
            try {
                bindF1();
            } catch (Throwable th2) {
            }
            try {
                bindPPS();
            } catch (Throwable th3) {
            }
        }
        if (wantShop || wantGold) {
            try {
                bindM();
            } catch (Throwable th4) {
            }
        }
        reportPending();
    }

    private static void reportPending() {
        StringBuilder sb = new StringBuilder();
        if (wantGift) {
            Set<String> set = BOUND;
            if (!set.contains("yf6")) {
                sb.append("yf6,");
            }
            if (!set.contains("f1")) {
                sb.append("f1,");
            }
            if (!set.contains("pps")) {
                sb.append("pps,");
            }
        }
        if ((wantShop || wantGold) && !BOUND.contains("m")) {
            sb.append("m,");
        }
        if (sb.length() > 0) {
            HookKit.log("HidePendant: still unbound -> " + ((Object) sb));
        } else {
            HookKit.log("HidePendant: all bindings OK");
        }
    }

    
    public static void retryBindings() {
        bindAll();
    }

    private static void hideView(View view) {
        if (view != null && HideCustom.masterOn()) {
            try {
                if (view.getVisibility() != 8) {
                    view.setVisibility(8);
                }
                if (view.getTag(HIDE_TAG_KEY) == null) {
                    String name = view.getClass().getName();
                    if (sLoggedClass.add(name) && sHideLog < 20) {
                        sHideLog++;
                        RemoveFeedVideoAds.coreLog(NAME, "藏起来 " + name + "（总开关=" + HideCustom.masterOn() + "）");
                    }
                }
                if (view.getTag(HIDE_TAG_KEY) == null) {
                    view.setTag(HIDE_TAG_KEY, Boolean.TRUE);
                    List<WeakReference<View>> list = HIDDEN_REFS;
                    if (list.size() < HIDDEN_MAX) {
                        list.add(new WeakReference<>(view));
                    }
                }
                startWatch();
            } catch (Throwable th) {
            }
        }
    }

    static void restoreAll() {
        int i = 0;
        while (true) {
            try {
                List<WeakReference<View>> list = HIDDEN_REFS;
                if (i < list.size()) {
                    WeakReference<View> weakReference = list.get(i);
                    View view = weakReference == null ? null : weakReference.get();
                    if (view != null) {
                        try {
                            view.setTag(HIDE_TAG_KEY, null);
                            if (view.getVisibility() == 8) {
                                view.setVisibility(0);
                            }
                        } catch (Throwable th) {
                        }
                    }
                    i++;
                } else {
                    list.clear();
                    watching = false;
                    return;
                }
            } catch (Throwable th2) {
                return;
            }
        }
    }

    
    public static void watchStep() {
        int i;
        if (!HideCustom.masterOn()) {
            watching = false;
            return;
        }
        try {
            int size = HIDDEN_REFS.size();
            int i2 = 0;
            i = 0;
            while (i2 < size) {
                try {
                    List<WeakReference<View>> list = HIDDEN_REFS;
                    WeakReference<View> weakReference = list.get(i2);
                    View view = weakReference == null ? null : weakReference.get();
                    if (view == null) {
                        list.remove(i2);
                        size--;
                    } else {
                        try {
                            if (view.getVisibility() != 8) {
                                view.setVisibility(8);
                            }
                        } catch (Throwable th) {
                        }
                        i++;
                        i2++;
                    }
                } catch (Throwable th2) {
                }
            }
        } catch (Throwable th3) {
            i = 0;
        }
        if (i > 0) {
            try {
                WATCH_H.postDelayed(new HidePendant$$ExternalSyntheticLambda0(), WATCH_MS);
                return;
            } catch (Throwable th4) {
                watching = false;
                return;
            }
        }
        watching = false;
    }

    private static void startWatch() {
        if (watching) {
            return;
        }
        watching = true;
        try {
            WATCH_H.postDelayed(new HidePendant$$ExternalSyntheticLambda0(), WATCH_MS);
        } catch (Throwable th) {
            watching = false;
        }
    }

    private static void bindPendantDispatch(String str, String str2, String str3) {
        Set<String> set = BOUND;
        if (set.contains(str2)) {
            return;
        }
        try {
            Class<?> clsLoadClass = loadClass(str);
            if (clsLoadClass == null) {
                HookKit.log("HidePendant: 找不到 " + str + "（混淆名可能已漂移）→ 本次跳过，稍后重试");
                return;
            }
            int iHookAllByName = HookKit.hookAllByName(clsLoadClass, "l", new HookKit.Before() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda7
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HidePendant.lambda$bindPendantDispatch$0(chain);
                }
            });
            if (iHookAllByName <= 0) {
                HookKit.log("HidePendant: " + str + " 里没有 l() 方法（名字漂移）→ 稍后重试");
            } else {
                set.add(str2);
                HookKit.log("HidePendant: " + str3 + ".l x" + iHookAllByName);
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$bindPendantDispatch$0(HookKit.Chain chain) {
        if (HideCustom.masterOn()) {
            chain.skip();
        }
    }

    private static void bindGB6() {
        bindPendantDispatch("gb6.m", "gb6", "gb6.m");
        String str = "yf6.m";
        try {
            String strPick = ClassScanner.pick("pendant.dispatch", "yf6.m");
            if (strPick != null && !strPick.isEmpty()) {
                str = strPick;
            }
        } catch (Throwable th) {
        }
        bindPendantDispatch(str, "yf6", str);
    }

    private static void bindF1() {
        Set<String> set = BOUND;
        if (set.contains("f1")) {
            return;
        }
        try {
            Class<?> clsLoadClass = loadClass("com.dragon.read.goldcoinbox.pendant.video.f1");
            if (clsLoadClass == null) {
                HookKit.log("HidePendant: 找不到福袋展示入口 f1（类名变了）→ 稍后重试");
                return;
            }
            int iHookAllByName = HookKit.hookAllByName(clsLoadClass, "d", new HookKit.Before() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda1
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HidePendant.lambda$bindF1$1(chain);
                }
            });
            if (iHookAllByName <= 0) {
                HookKit.log("HidePendant: f1 里没有 d() 方法（名字漂移）→ 稍后重试");
            } else {
                set.add("f1");
                HookKit.log("HidePendant: f1.d x" + iHookAllByName);
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$bindF1$1(HookKit.Chain chain) {
        if (HideCustom.masterOn()) {
            chain.skip();
        }
    }

    private static void bindPPS() {
        Set<String> set = BOUND;
        if (set.contains("pps")) {
            return;
        }
        try {
            Class<?> clsLoadClass = loadClass("com.bytedance.ug.sdk.novel.pendant.PlanPendantServiceImpl");
            if (clsLoadClass == null) {
                return;
            }
            int iHookAllByName = HookKit.hookAllByName(clsLoadClass, "triggerEvent", new HookKit.Before() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda2
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HidePendant.lambda$bindPPS$2(chain);
                }
            });
            set.add("pps");
            HookKit.log("HidePendant: pps.triggerEvent x" + iHookAllByName);
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$bindPPS$2(HookKit.Chain chain) {
        if (HideCustom.masterOn()) {
            try {
                Object obj = (chain.args() == null || chain.args().isEmpty()) ? null : chain.args().get(0);
                if (obj != null && String.valueOf(obj).contains("pendant")) {
                    chain.skip();
                }
            } catch (Throwable th) {
                chain.skip();
            }
        }
    }

    private static void sweepViews(Object obj) {
        try {
            Class<?> cls = obj.getClass();
            List<Field> arrayList = SWEEP_CACHE.get(cls);
            if (arrayList == null) {
                arrayList = new ArrayList<>();
                for (Field field : cls.getDeclaredFields()) {
                    try {
                        if (View.class.isAssignableFrom(field.getType())) {
                            field.setAccessible(true);
                            arrayList.add(field);
                        }
                    } catch (Throwable th) {
                    }
                }
                SWEEP_CACHE.put(cls, arrayList);
            }
            Iterator<Field> it = arrayList.iterator();
            while (it.hasNext()) {
                Object obj2 = it.next().get(obj);
                if (obj2 instanceof View) {
                    hideView((View) obj2);
                }
            }
        } catch (Throwable th2) {
        }
    }

    private static void bindM() {
        if (BOUND.contains("m")) {
            return;
        }
        String str = "com.dragon.read.pages.main.m";
        try {
            String strPick = ClassScanner.pick("pendant.main", "com.dragon.read.pages.main.m");
            if (strPick != null && !strPick.isEmpty()) {
                str = strPick;
            }
        } catch (Throwable th) {
        }
        try {
            Class<?> clsLoadClass = loadClass(str);
            if (clsLoadClass == null) {
                HookKit.log("HidePendant: 找不到赚钱 Tab 绑定类 " + str + "（类名变了）→ 稍后重试");
                return;
            }
            HookKit.log("HidePendant: m.b x" + HookKit.hookAllByName(clsLoadClass, "b", new HookKit.Before() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda3
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HidePendant.lambda$bindM$3(chain);
                }
            }));
            HookKit.log("HidePendant: m.a x" + HookKit.hookAllByName(clsLoadClass, "a", new HookKit.Before() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda4
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    HidePendant.lambda$bindM$4(chain);
                }
            }));
            int iHookAllAfterByName = HookKit.hookAllAfterByName(clsLoadClass, "c", new HookKit.After() { // from class: com.hgdj.mod.HidePendant$$ExternalSyntheticLambda5
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    HidePendant.lambda$bindM$5(obj, obj2, list);
                }
            });
            BOUND.add("m");
            HookKit.log("HidePendant: m.c(view-sweep) x" + iHookAllAfterByName);
        } catch (Throwable th2) {
        }
    }

    static /* synthetic */ void lambda$bindM$3(HookKit.Chain chain) {
        try {
            Object obj = (chain.args() == null || chain.args().isEmpty()) ? null : chain.args().get(0);
            if (obj != null && matchWanted(String.valueOf(callMethod(obj, "a")))) {
                sweepViews(obj);
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$bindM$4(HookKit.Chain chain) {
        try {
            Object obj = null;
            Object obj2 = (chain.args() == null || chain.args().isEmpty()) ? null : chain.args().get(0);
            if (obj2 != null && matchWanted(String.valueOf(obj2))) {
                List<Object> listArgs = chain.args();
                if (listArgs != null && listArgs.size() > 1) {
                    obj = listArgs.get(1);
                }
                if (obj != null) {
                    sweepViews(obj);
                }
            }
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ void lambda$bindM$5(Object obj, Object obj2, List list) {
        if (list != null) {
            try {
                if (list.size() >= 2 && obj2 != null) {
                    if (matchWanted(list.get(1) != null ? String.valueOf(list.get(1)) : Config.SPONSOR_CODE)) {
                        Object objCallMethod = callMethod(obj2, "getView");
                        if (objCallMethod instanceof View) {
                            hideView((View) objCallMethod);
                        }
                        sweepViews(obj2);
                    }
                }
            } catch (Throwable th) {
            }
        }
    }

    private static boolean matchWanted(String str) {
        if (str == null) {
            return false;
        }
        if (wantShop && str.contains("ShopMall")) {
            return true;
        }
        return wantGold && str.contains("LuckyBenefit");
    }

    private static Class<?> loadClass(String str) {
        return HookKit.loadClass(classLoader, str);
    }

    private static Object callMethod(Object obj, String str) {
        try {
            for (Method method : obj.getClass().getMethods()) {
                if (method.getName().equals(str)) {
                    return method.invoke(obj, new Object[0]);
                }
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }
}
