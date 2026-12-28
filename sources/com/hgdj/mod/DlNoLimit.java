package com.hgdj.mod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;


public final class DlNoLimit {
    private static final String AB_CACHE_TYPE = "tm5.a";
    private static final String AB_FACADE = "hu5.i";
    private static final int BIG_LIMIT = 100000;
    private static final String CHECK_METHOD = "checkBeforeDownload";
    private static final String DLG_A = "com.dragon.read.component.shortvideo.impl.moredialog.download.a";
    private static final String DLG_C = "com.dragon.read.component.shortvideo.impl.moredialog.download.c";
    private static final int ERR_OUTSIDE_TABLE = 200000;
    private static final int ERR_TODAY_EPISODE = 200001;
    private static final int ERR_TOTAL_SERIES = 200002;
    private static final String LIMIT_OBJ = "nt5.h";
    public static final String NAME = "DlNoLimit";
    private static final String SVC_IMPL = "com.dragon.read.component.download.impl.video.VideoDownloadServiceImpl";
    private static volatile boolean sCacheApplied;
    private static final String[] AB_CACHE_FIELDS = {"b", "c"};
    private static final String[] AB_KEYS = {"video_download_limit_expansion_v711", "all_download_limit", "today_download_limit"};

    private DlNoLimit() {
    }

    static boolean enabled() {
        try {
            return ConfigIO.getBoolean(ConfigIO.readAll(), Config.KEY_DL_LIMIT, Config.def(Config.KEY_DL_LIMIT));
        } catch (Throwable th) {
            return false;
        }
    }

    private static void coreLog(String str) {
        try {
            RemoveFeedVideoAds.coreLog(NAME, str);
        } catch (Throwable th) {
        }
    }

    public static void install(ClassLoader classLoader) {
        if (!enabled()) {
            coreLog("开关未开（dl_no_limit 不是 true），跳过安装");
            return;
        }
        hookLimitCtors(classLoader);
        boolean zApplyCachedLimit = applyCachedLimit(classLoader);
        hookCheckEntry(classLoader);
        hookAbCacheGet(classLoader);
        hookDialogs(classLoader);
        coreLog("安装完成：构造器挂钩 + 缓存改写=" + zApplyCachedLimit + " + 判定入口补挂 + 弹窗兜底");
    }

    private static void hookLimitCtors(ClassLoader classLoader) {
        try {
            final Class<?> clsLoadClass = HookKit.loadClass(classLoader, LIMIT_OBJ);
            if (clsLoadClass == null) {
                coreLog("未找到上限配置类 nt5.h（版本不符），仅靠弹窗兜底");
            } else {
                coreLog("上限配置构造器挂钩 x" + HookKit.hookAllConstructors(clsLoadClass, new HookKit.After() { // from class: com.hgdj.mod.DlNoLimit$$ExternalSyntheticLambda3
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        DlNoLimit.lambda$hookLimitCtors$0(clsLoadClass, obj, obj2, list);
                    }
                }) + "（" + clsLoadClass.getName() + "）");
            }
        } catch (Throwable th) {
            coreLog("上限配置挂钩失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookLimitCtors$0(Class cls, Object obj, Object obj2, List list) {
        int iRaiseAllInts;
        if (obj != null && enabled() && (iRaiseAllInts = raiseAllInts(obj)) > 0) {
            coreLog("上限已放大（构造器路径）" + cls.getName() + " 命中 int 字段 " + iRaiseAllInts + " 个 → " + BIG_LIMIT);
        }
    }

    private static int raiseAllInts(Object obj) {
        int i = 0;
        try {
            Field[] declaredFields = obj.getClass().getDeclaredFields();
            int length = declaredFields.length;
            int i2 = 0;
            while (i < length) {
                try {
                    Field field = declaredFields[i];
                    try {
                        if (field.getType() == Integer.TYPE && !Modifier.isStatic(field.getModifiers())) {
                            field.setAccessible(true);
                            if (field.getInt(obj) < BIG_LIMIT && writeInt(obj, field, BIG_LIMIT)) {
                                i2++;
                            }
                        }
                    } catch (Throwable th) {
                    }
                    i++;
                } catch (Throwable th2) {
                    i = i2;
                    return i;
                }
            }
            return i2;
        } catch (Throwable th3) {
        }
    }

    private static boolean writeInt(Object obj, Field field, int i) {
        try {
            field.setInt(obj, i);
            return true;
        } catch (Throwable th) {
            try {
                Field declaredField = Field.class.getDeclaredField("accessFlags");
                declaredField.setAccessible(true);
                declaredField.setInt(field, field.getInt(declaredField) & (-17));
            } catch (Throwable th2) {
            }
            try {
                Field declaredField2 = Field.class.getDeclaredField("modifiers");
                declaredField2.setAccessible(true);
                declaredField2.setInt(field, field.getModifiers() & (-17));
            } catch (Throwable th3) {
            }
            try {
                field.setInt(obj, i);
                return true;
            } catch (Throwable th4) {
                coreLog("写字段 " + field.getName() + " 失败 " + th4);
                return false;
            }
        }
    }

    
    private static boolean applyCachedLimit(ClassLoader classLoader) {
        boolean z;
        Object objUnwrap;
        int iRaiseAllInts;
        if (sCacheApplied) {
            return true;
        }
        boolean z2 = false;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, AB_FACADE);
            if (clsLoadClass == null) {
                return false;
            }
            z = false;
            for (String str : AB_CACHE_FIELDS) {
                try {
                    Object objStaticField = staticField(clsLoadClass, str);
                    if (objStaticField != null) {
                        for (String str2 : AB_KEYS) {
                            Object objMapGet = mapGet(objStaticField, str2);
                            if (objMapGet != null && (objUnwrap = unwrap(objMapGet)) != null && (iRaiseAllInts = raiseAllInts(objUnwrap)) > 0) {
                                try {
                                    coreLog("上限已放大（缓存路径 " + str + "/" + str2 + "）：" + objUnwrap.getClass().getName() + " 命中 int 字段 " + iRaiseAllInts + " 个 → " + BIG_LIMIT);
                                    z = true;
                                } catch (Throwable th) {
                                    th = th;
                                    z2 = true;
                                }
                            }
                        }
                    }
                } catch (Throwable th2) {
                    th = th2;
                    z2 = z;
                }
            }
            if (z) {
                sCacheApplied = true;
            }
            return z;
        } catch (Throwable th3) {
            th = th3;
        }
        coreLog("缓存路径改写异常 " + th);
        z = z2;
        if (z) {
            sCacheApplied = true;
        }
        return z;
    }

    private static Object unwrap(Object obj) {
        Object objCallNoArg = callNoArg(obj, "getSecond");
        if (objCallNoArg != null) {
            return objCallNoArg;
        }
        Object objCallNoArg2 = callNoArg(obj, "getFirst");
        return objCallNoArg2 != null ? objCallNoArg2 : obj;
    }

    private static void hookCheckEntry(final ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, SVC_IMPL);
            if (clsLoadClass == null) {
                coreLog("未找到判定实现 com.dragon.read.component.download.impl.video.VideoDownloadServiceImpl（不致命）");
            } else {
                coreLog("判定入口补挂 com.dragon.read.component.download.impl.video.VideoDownloadServiceImpl#checkBeforeDownload x" + HookKit.hookAllByName(clsLoadClass, CHECK_METHOD, new HookKit.Before() { // from class: com.hgdj.mod.DlNoLimit$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        DlNoLimit.lambda$hookCheckEntry$1(classLoader, chain);
                    }
                }));
            }
        } catch (Throwable th) {
            coreLog("判定入口补挂失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookCheckEntry$1(ClassLoader classLoader, HookKit.Chain chain) {
        if (!sCacheApplied && enabled()) {
            applyCachedLimit(classLoader);
        }
    }

    private static void hookAbCacheGet(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, AB_CACHE_TYPE);
            if (clsLoadClass == null) {
                coreLog("未找到 AB 缓存类 tm5.a（不致命）");
            } else {
                coreLog("AB 缓存取值挂钩 tm5.a#get(after) x" + HookKit.hookAllAfterByName(clsLoadClass, "get", new HookKit.After() { // from class: com.hgdj.mod.DlNoLimit$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        DlNoLimit.lambda$hookAbCacheGet$2(obj, obj2, list);
                    }
                }));
            }
        } catch (Throwable th) {
            coreLog("AB 缓存取值挂钩失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookAbCacheGet$2(Object obj, Object obj2, List list) {
        Object objUnwrap;
        int iRaiseAllInts;
        if (obj2 == null || !enabled() || sCacheApplied || list == null || list.isEmpty()) {
            return;
        }
        boolean z = false;
        Object obj3 = list.get(0);
        if (obj3 instanceof String) {
            String str = (String) obj3;
            for (String str2 : AB_KEYS) {
                if (str2.equals(str)) {
                    z = true;
                    break;
                }
            }
            if (z && (objUnwrap = unwrap(obj2)) != null && (iRaiseAllInts = raiseAllInts(objUnwrap)) > 0) {
                sCacheApplied = true;
                coreLog("上限已放大（取出路径 " + str + "）：" + objUnwrap.getClass().getName() + " 命中 int 字段 " + iRaiseAllInts + " 个 → " + BIG_LIMIT);
            }
        }
    }

    private static void hookDialogs(ClassLoader classLoader) {
        hookOneDialog(classLoader, DLG_A, "Y");
        hookOneDialog(classLoader, DLG_C, "d");
    }

    private static void hookOneDialog(ClassLoader classLoader, final String str, final String str2) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
            if (clsLoadClass == null) {
                coreLog("未找到弹窗类 " + str);
            } else {
                coreLog("弹窗兜底挂钩 " + str + "#" + str2 + " x" + HookKit.hookAllByName(clsLoadClass, str2, new HookKit.Before() { // from class: com.hgdj.mod.DlNoLimit$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        DlNoLimit.lambda$hookOneDialog$3(str, str2, chain);
                    }
                }));
            }
        } catch (Throwable th) {
            coreLog("弹窗兜底挂钩失败 " + str + " " + th);
        }
    }

    static /* synthetic */ void lambda$hookOneDialog$3(String str, String str2, HookKit.Chain chain) {
        List<Object> listArgs;
        if (!enabled() || (listArgs = chain.args()) == null || listArgs.isEmpty() || !(listArgs.get(0) instanceof Number)) {
            return;
        }
        int iIntValue = ((Number) listArgs.get(0)).intValue();
        if (iIntValue == ERR_TODAY_EPISODE || iIntValue == ERR_TOTAL_SERIES) {
            chain.setArg(0, Integer.valueOf(ERR_OUTSIDE_TABLE));
            coreLog("拦下上限提示 errCode=0x" + Integer.toHexString(iIntValue) + " → 改写为 0x" + Integer.toHexString(ERR_OUTSIDE_TABLE) + " @" + str + "#" + str2);
        }
    }

    private static Object staticField(Class<?> cls, String str) {
        try {
            Field declaredField = cls.getDeclaredField(str);
            declaredField.setAccessible(true);
            return declaredField.get(null);
        } catch (Throwable th) {
            return null;
        }
    }

    private static Object mapGet(Object obj, String str) {
        try {
            Method method = obj.getClass().getMethod("get", Object.class);
            method.setAccessible(true);
            return method.invoke(obj, str);
        } catch (Throwable th) {
            return null;
        }
    }

    private static Object callNoArg(Object obj, String str) {
        if (obj == null) {
            return null;
        }
        try {
            Method method = obj.getClass().getMethod(str, new Class[0]);
            method.setAccessible(true);
            return method.invoke(obj, new Object[0]);
        } catch (Throwable th) {
            return null;
        }
    }
}
