package com.hgdj.mod;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


public final class OneStopAd {
    private static final String DEF_MUNION = "com.dragon.read.ad.onestop.munion.adapter.MUnionSeriesAdSdkHostAdapter";
    private static final String DEF_PRIV = "com.dragon.read.ad.shortseries.privilege.b";
    private static final String DEF_SDK = "com.dragon.read.ad.onestop.seriessdk.adapter.j";
    private static final String KEY_MUNION = "ads.onestop.munion";
    private static final String KEY_PRIV = "ads.privilege";
    private static final String KEY_SDK = "ads.onestop.sdk";
    public static final String NAME = "OneStopAd";
    private static final String SKIP_REASON = "短剧中插免广权益生效";
    private static volatile int yLogged;
    private static volatile int zLogged;
    private static final String[] PRIV_METHODS = {"m", "h", "i", "j"};
    private static final Map<String, String> SOURCE = new ConcurrentHashMap();
    private static final Set<String> PRIV_SEEN = Collections.synchronizedSet(new HashSet());

    private OneStopAd() {
    }

    public static void install(ClassLoader classLoader) {
        bindHost(classLoader, KEY_MUNION, resolve(KEY_MUNION, DEF_MUNION), "联盟");
        bindHost(classLoader, KEY_SDK, resolve(KEY_SDK, DEF_SDK), "SDK");
        bindPrivilege(classLoader, KEY_PRIV, resolve(KEY_PRIV, DEF_PRIV));
    }

    private static String resolve(String str, String str2) {
        try {
            String str3 = ClassScanner.get(str);
            if (str3 != null && str3.length() > 0) {
                String strHowOf = ClassScanner.howOf(str);
                Map<String, String> map = SOURCE;
                if (strHowOf == null || strHowOf.length() == 0) {
                    strHowOf = "扫描命中";
                }
                map.put(str, strHowOf);
                return str3;
            }
        } catch (Throwable th) {
        }
        SOURCE.put(str, "兜底：写死的默认名（扫描没找到，换红果版本后重点看这条）");
        return str2;
    }

    private static String source(String str) {
        String str2 = SOURCE.get(str);
        return str2 == null ? "?" : str2;
    }

    private static void bindHost(ClassLoader classLoader, String str, String str2, final String str3) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
            if (clsLoadClass == null) {
                adQuiet("一站式广告·宿主（" + str3 + "）没找到 " + str2 + "（" + source(str) + "）");
                return;
            }
            adQuiet("一站式广告·宿主（" + str3 + "）已接管 y x" + HookKit.hookAllByName(clsLoadClass, "y", new HookKit.Before() { // from class: com.hgdj.mod.OneStopAd$$ExternalSyntheticLambda0
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    OneStopAd.lambda$bindHost$0(str3, chain);
                }
            }) + "、诊断 z x" + HookKit.hookAllByName(clsLoadClass, "z", new HookKit.Before() { // from class: com.hgdj.mod.OneStopAd$$ExternalSyntheticLambda1
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    OneStopAd.lambda$bindHost$1(str3, chain);
                }
            }) + " → " + str2 + "（" + source(str) + "）");
        } catch (Throwable th) {
            adQuiet("一站式广告·宿主（" + str3 + "）安装失败：" + th);
        }
    }

    static /* synthetic */ void lambda$bindHost$0(String str, HookKit.Chain chain) {
        int i = yLogged;
        yLogged = i + 1;
        if (i < 40) {
            adLog("[一站式广告] " + str + " y() → 不出广告（" + SKIP_REASON + "）", true);
        }
        chain.setResult(SKIP_REASON);
    }

    static /* synthetic */ void lambda$bindHost$1(String str, HookKit.Chain chain) {
        int i = zLogged;
        zLogged = i + 1;
        if (i < 20) {
            adLog("[一站式广告·诊断] " + str + " z() 仍被调用 → 还有别的放行路径", true);
        }
    }

    private static void bindPrivilege(ClassLoader classLoader, String str, String str2) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, str2);
            if (clsLoadClass == null) {
                adQuiet("短剧免广权益判定没找到 " + str2 + "（" + source(str) + "）");
                return;
            }
            int iHookAllByName = 0;
            for (final String str3 : PRIV_METHODS) {
                iHookAllByName += HookKit.hookAllByName(clsLoadClass, str3, new HookKit.Before() { // from class: com.hgdj.mod.OneStopAd$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        OneStopAd.lambda$bindPrivilege$2(str3, chain);
                    }
                }, true);
            }
            adQuiet("短剧免广权益判定已接管 x" + iHookAllByName + "（m/h/i/j → true） → " + str2 + "（" + source(str) + "）");
        } catch (Throwable th) {
            adQuiet("短剧免广权益判定安装失败：" + th);
        }
    }

    static /* synthetic */ void lambda$bindPrivilege$2(String str, HookKit.Chain chain) {
        if (!"m".equals(str) && PRIV_SEEN.add(str)) {
            adLog("[免广权益] " + str + "() → true", true);
        }
        chain.setResult(Boolean.TRUE);
    }

    private static void adLog(String str, boolean z) {
        RemoveFeedVideoAds.adLog(NAME, str, z);
    }

    private static void adQuiet(String str) {
        RemoveFeedVideoAds.insQuiet(NAME, str);
    }
}
