package com.hgdj.mod;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public final class QuickEntry {
    private static final float BOTTOM_RATIO = 0.65f;
    private static final int ENTRY_TAG = 2112883389;
    private static final int MAX_DEPTH = 30;
    private static final float MAX_TARGET_RATIO = 0.3f;
    private static final int MAX_VISIT = 2000;
    private static final String MINE_TEXT = "我的";
    private static final String MINE_TYPE = "MyProfile";
    public static final String NAME = "QuickEntry";
    private static volatile Activity act;
    private static volatile boolean sBound;
    private static final long[] RETRY_MS = {300, 1200, 3000};
    private static final Set<String> SEEN_TYPES = new HashSet();
    private static final Handler H = new Handler(Looper.getMainLooper());

    private QuickEntry() {
    }

    public static void install(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.widget.BottomTabBarLayout");
            if (clsLoadClass != null) {
                HookKit.hookAfter(clsLoadClass, "P1", new HookKit.After() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        QuickEntry.bindHolder(QuickEntry.first(list));
                    }
                });
                HookKit.hookAfter(clsLoadClass, "R1", new HookKit.After() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        QuickEntry.bindHolder(QuickEntry.first(list));
                    }
                });
                HookKit.log("QuickEntry: 底栏按钮钩子已挂（P1/R1 x2, 列表 x" + HookKit.hookAllAfterByName(clsLoadClass, "getTabButtonList", new HookKit.After() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda3
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        QuickEntry.bindAll(obj2);
                    }
                }) + "）");
            } else {
                HookKit.log("QuickEntry: 未找到 BottomTabBarLayout，改用兜底扫描");
            }
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "com.dragon.read.pages.main.MainFragmentActivity");
            if (clsLoadClass2 != null) {
                HookKit.hookAfter(clsLoadClass2, "onResume", new HookKit.After() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda4
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        QuickEntry.lambda$install$3(obj, obj2, list);
                    }
                });
            } else {
                HookKit.log("QuickEntry: 未找到主页 Activity（兜底扫描不可用）");
            }
            HookKit.log("QuickEntry: 已装 —— 长按底栏「我的」= 打开白果助手");
        } catch (Throwable th) {
            HookKit.log("QuickEntry: 安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$install$3(Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            enter((Activity) obj);
        }
    }

    
    public static void bindAll(Object obj) {
        try {
            if (obj instanceof List) {
                List list = (List) obj;
                for (int i = 0; i < list.size(); i++) {
                    bindHolder(list.get(i));
                }
            }
        } catch (Throwable th) {
        }
    }

    
    public static void bindHolder(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            if (!isMineHolder(obj)) {
                return;
            }
            Object objCall = call(obj, "getView");
            if (objCall instanceof View) {
                bindTarget((View) objCall);
            } else {
                Object objCall2 = call(obj, "g");
                if (objCall2 instanceof View) {
                    bindTarget((View) objCall2);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean isMineHolder(Object obj) {
        try {
            Object objCall = call(obj, "a");
            if (objCall != null) {
                String strValueOf = String.valueOf(objCall);
                Set<String> set = SEEN_TYPES;
                if (set.add(strValueOf) && set.size() <= 12) {
                    HookKit.log("QuickEntry: 底栏 tab 类型 = " + strValueOf);
                }
                if (strValueOf.contains(MINE_TYPE)) {
                    return true;
                }
            }
            Object objCall2 = call(obj, "getView");
            if (!(objCall2 instanceof View) || !subtreeHasText((View) objCall2, MINE_TEXT, 0)) {
                return false;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static void bindTarget(View view) {
        if (view == null) {
            return;
        }
        try {
            if (view.getTag(ENTRY_TAG) != null) {
                return;
            }
            view.setTag(ENTRY_TAG, Boolean.TRUE);
            view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda0
                @Override // android.view.View.OnLongClickListener
                public final boolean onLongClick(View view2) {
                    return QuickEntry.onLongClick(view2);
                }
            });
            sBound = true;
            HookKit.log("QuickEntry: 已给底栏「我的」挂长按 -> " + view.getClass().getName());
        } catch (Throwable th) {
        }
    }

    private static void enter(Activity activity) {
        act = activity;
        if (sBound) {
            return;
        }
        for (long j : RETRY_MS) {
            try {
                H.postDelayed(new Runnable() { // from class: com.hgdj.mod.QuickEntry$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        QuickEntry.scanDecor();
                    }
                }, j);
            } catch (Throwable th) {
            }
        }
    }

    
    public static void scanDecor() {
        Activity activity;
        View decorView;
        int i;
        try {
            if (sBound || (activity = act) == null || (decorView = activity.getWindow().getDecorView()) == null || (i = activity.getResources().getDisplayMetrics().heightPixels) <= 0) {
                return;
            }
            walk(decorView, i, 0, new int[]{0});
        } catch (Throwable th) {
        }
    }

    private static void walk(View view, int i, int i2, int[] iArr) {
        View viewClickableAncestor;
        if (view == null || i2 > MAX_DEPTH) {
            return;
        }
        try {
            int i3 = iArr[0];
            if (i3 >= MAX_VISIT) {
                return;
            }
            iArr[0] = i3 + 1;
            if (isMineLabel(view, i) && (viewClickableAncestor = clickableAncestor(view, i)) != null) {
                bindTarget(viewClickableAncestor);
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i4 = 0; i4 < childCount; i4++) {
                    walk(viewGroup.getChildAt(i4), i, i2 + 1, iArr);
                }
            }
        } catch (Throwable th) {
        }
    }

    private static boolean isMineLabel(View view, int i) {
        try {
            if (view.getVisibility() != 0 || !labelIsMine(view)) {
                return false;
            }
            int[] iArr = new int[2];
            view.getLocationOnScreen(iArr);
            if (iArr[1] < i * BOTTOM_RATIO) {
                return false;
            }
            return true;
        } catch (Throwable th) {
            return false;
        }
    }

    private static boolean labelIsMine(View view) {
        CharSequence contentDescription;
        CharSequence text;
        try {
            String strTrim = (!(view instanceof TextView) || (text = ((TextView) view).getText()) == null) ? null : text.toString().trim();
            if ((strTrim == null || strTrim.length() == 0) && (contentDescription = view.getContentDescription()) != null) {
                strTrim = contentDescription.toString().trim();
            }
            return strTrim != null && MINE_TEXT.equals(strTrim);
        } catch (Throwable th) {
            return false;
        }
    }

    private static View clickableAncestor(View view, int i) {
        int height;
        int i2 = 0;
        while (view != null) {
            int i3 = i2 + 1;
            if (i2 >= 6) {
                break;
            }
            try {
                if (view.isClickable() && (height = view.getHeight()) > 0 && height < i * MAX_TARGET_RATIO) {
                    return view;
                }
                Object parent = view.getParent();
                view = parent instanceof View ? (View) parent : null;
                i2 = i3;
            } catch (Throwable th) {
            }
        }
        return null;
    }

    
    public static boolean onLongClick(View view) {
        try {
            Activity activity = act;
            if ((activity == null || activity.isFinishing()) && view != null && (view.getContext() instanceof Activity)) {
                activity = (Activity) view.getContext();
            }
            if (activity != null && !activity.isFinishing()) {
                HookKit.log("QuickEntry: 长按底栏「我的」→ 打开白果助手");
                InjectSettings.showDialog(activity);
                return true;
            }
            return false;
        } catch (Throwable th) {
            HookKit.log("QuickEntry: 打开白果助手失败 " + th);
            return false;
        }
    }

    private static Object first(List<Object> list) {
        if (list != null) {
            try {
                if (list.isEmpty()) {
                    return null;
                }
                return list.get(0);
            } catch (Throwable th) {
                return null;
            }
        }
        return null;
    }

    private static Object call(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        try {
            for (Method method : obj.getClass().getMethods()) {
                if (method.getName().equals(str) && method.getParameterTypes().length == 0) {
                    return method.invoke(obj, new Object[0]);
                }
            }
        } catch (Throwable th) {
        }
        return null;
    }

    private static boolean subtreeHasText(View view, String str, int i) {
        CharSequence text;
        if (view == null || i > 6) {
            return false;
        }
        try {
            if ((view instanceof TextView) && (text = ((TextView) view).getText()) != null && text.toString().trim().contains(str)) {
                return true;
            }
            CharSequence contentDescription = view.getContentDescription();
            if (contentDescription != null && contentDescription.toString().trim().contains(str)) {
                return true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                int childCount = viewGroup.getChildCount();
                for (int i2 = 0; i2 < childCount; i2++) {
                    if (subtreeHasText(viewGroup.getChildAt(i2), str, i + 1)) {
                        return true;
                    }
                }
            }
        } catch (Throwable th) {
        }
        return false;
    }
}
