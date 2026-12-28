package com.hgdj.mod;

import android.content.Context;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public final class AdGate {
    private static final String AUDIO_AD = "com.dragon.read.ad.banner.impl.HongguoAudioAdServiceImpl";
    private static final String AUDIO_DYN = "com.dragon.read.ad.audioad.DynamicAdServiceImpl";
    private static final String AVAIL_CFG = "com.dragon.read.base.ssconfig.model.AdAvailableConfig";
    private static final String AVAIL_IFACE_IMPL = "com.dragon.read.base.ssconfig.settings.interfaces.IAdAvailableConfig$$Impl";
    private static final String BANNER_NATURAL = "com.dragon.read.ad.banner.manager.ReaderNaturalFlowBannerRequestManager";
    private static final String BANNER_UTIL = "com.dragon.read.ad.banner.manager.BannerAdConfigUtil";
    public static final String NAME = "AdGate";
    private static final String NS_AD = "com.dragon.read.component.biz.impl.NsAdImpl";
    private static final String NS_UTILS_DEPEND = "com.dragon.read.component.NsUtilsDependImpl";
    private static final String OPENING_SCREEN_ACT = "com.dragon.read.ad.openingscreenad.OpeningScreenADActivity";
    private static final String TC3 = "tc3.a";
    private static final String TOMATO_VIEW = "p13.a";
    private static volatile int sApiHits;
    private static volatile int sCfgFailed;
    private static volatile int sCfgKilled;
    private static volatile int sGateHits;
    private static volatile int sReaderAdHits;
    private static volatile int sShowHits;
    private static volatile int sSplashHits;
    private static final Set<String> POS_SEEN = Collections.synchronizedSet(new HashSet());
    private static final String[] AVAIL_FIELDS = {"readerAdAvailable", "splashAdAvailable", "shortSeriesAdAvailable", "otherAdExcludeCoinAvailable"};

    private AdGate() {
    }

    private static void log(String str) {
        RemoveFeedVideoAds.coreQuiet(NAME, str);
    }

    private static void logKeep(String str) {
        RemoveFeedVideoAds.adLog(NAME, str, true);
    }

    public static void install(ClassLoader classLoader) {
        hookPositionGate(classLoader);
        hookApiFacade(classLoader);
        hookAvailConfig(classLoader);
        hookAvailView(classLoader);
        hookBanner(classLoader);
        hookAudioAd(classLoader);
        hookReaderAd(classLoader);
        hookSplashAd(classLoader);
        RemoveFeedVideoAds.adLog(NAME, "广告总闸装载完成（位置闸命中 " + sGateHits + " / API 命中 " + sApiHits + " / 配置改写 " + sCfgKilled + (sCfgFailed > 0 ? "（失败 " + sCfgFailed + "）" : Config.SPONSOR_CODE) + " / 阅读器广告判定 已挂 / 开屏广告 已挂）", true);
    }

    private static void hookPositionGate(ClassLoader classLoader) {
        String str = TC3;
        String str2 = "兜底：写死的 7.3.9.32 实测名（扫描没命中）";
        try {
            String strPick = ClassScanner.pick("ads.gate", null);
            if (strPick != null && strPick.length() > 0) {
                try {
                    String strHowOf = ClassScanner.howOf("ads.gate");
                    if (strHowOf == null || strHowOf.length() == 0) {
                        strHowOf = "扫描命中";
                    }
                    str2 = strHowOf;
                    str = strPick;
                } catch (Throwable th) {
                    str = strPick;
                }
            }
        } catch (Throwable th2) {
        }
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
        if (clsLoadClass == null) {
            log("位置闸没找到 " + str + "（" + str2 + "）→ 依赖 API 层兜底");
            return;
        }
        log("位置闸 " + clsLoadClass.getName() + "（" + str2 + "）：b(String)->false=" + HookKit.hookBeforeExact(clsLoadClass, "b", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda6
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                AdGate.lambda$hookPositionGate$0(chain);
            }
        }) + " d(String)->false=" + HookKit.hookBeforeExact(clsLoadClass, "d", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda7
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                AdGate.lambda$hookPositionGate$1(chain);
            }
        }));
    }

    static /* synthetic */ void lambda$hookPositionGate$0(HookKit.Chain chain) {
        try {
            Object obj = chain.args().isEmpty() ? null : chain.args().get(0);
            if (obj instanceof String) {
                Set<String> set = POS_SEEN;
                if (set.size() < 20 && set.add((String) obj)) {
                    logKeep("位置闸：position=" + obj + " → 不出广告");
                }
            }
        } catch (Throwable th) {
        }
        sGateHits++;
        chain.setResult(Boolean.FALSE);
    }

    static /* synthetic */ void lambda$hookPositionGate$1(HookKit.Chain chain) {
        sGateHits++;
        chain.setResult(Boolean.FALSE);
    }

    private static void hookApiFacade(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, NS_AD);
        if (clsLoadClass == null) {
            log("API 门面没找到 com.dragon.read.component.biz.impl.NsAdImpl");
        } else {
            log("API 门面 " + clsLoadClass.getName() + "#checkAdAvailable(String,String)->false=" + HookKit.hookBeforeExact(clsLoadClass, "checkAdAvailable", new Class[]{String.class, String.class}, new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda0
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    AdGate.lambda$hookApiFacade$2(chain);
                }
            }));
        }
    }

    static /* synthetic */ void lambda$hookApiFacade$2(HookKit.Chain chain) {
        int i = sApiHits;
        sApiHits = i + 1;
        if (i < 20) {
            logKeep("API 门面 checkAdAvailable(position,source) → false");
        }
        chain.setResult(Boolean.FALSE);
    }

    private static void hookAvailConfig(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, AVAIL_IFACE_IMPL);
        if (clsLoadClass == null) {
            log("配置取值口没找到 com.dragon.read.base.ssconfig.settings.interfaces.IAdAvailableConfig$$Impl");
        } else {
            log("配置取值口 " + clsLoadClass.getName() + "#getConfig 已挂 x" + HookKit.hookAllAfterByName(clsLoadClass, "getConfig", new HookKit.After() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda5
                @Override // com.hgdj.mod.HookKit.After
                public final void call(Object obj, Object obj2, List list) {
                    AdGate.killAvailConfig(obj2);
                }
            }) + "（拿到即改写为全 false）");
        }
    }

    
    public static void killAvailConfig(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            Class<?> cls = obj.getClass();
            boolean z = false;
            for (String str : AVAIL_FIELDS) {
                Field fieldFieldOf = fieldOf(cls, str);
                if (fieldFieldOf != null) {
                    try {
                        fieldFieldOf.setAccessible(true);
                        if (fieldFieldOf.getBoolean(obj)) {
                            fieldFieldOf.setBoolean(obj, false);
                            z = true;
                        }
                    } catch (Throwable th) {
                        int i = sCfgFailed;
                        sCfgFailed = i + 1;
                        if (i == 0) {
                            logKeep("配置字段 " + str + " 改写失败（final/隐藏类，已忽略）：" + th);
                        }
                    }
                }
            }
            if (z) {
                int i2 = sCfgKilled;
                sCfgKilled = i2 + 1;
                if (i2 == 0) {
                    logKeep("广告可用性配置已固定为「全 false」（reader/splash/shortSeries/otherAdExcludeCoin）");
                }
            }
        } catch (Throwable th2) {
            int i3 = sCfgFailed;
            sCfgFailed = i3 + 1;
            if (i3 == 0) {
                logKeep("配置改写整体失败（已忽略）：" + th2);
            }
        }
    }

    private static void hookAvailView(ClassLoader classLoader) {
        String str = TOMATO_VIEW;
        try {
            String strPick = ClassScanner.pick("adg.tomato", TOMATO_VIEW);
            if (strPick != null && !strPick.isEmpty()) {
                str = strPick;
            }
        } catch (Throwable th) {
        }
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
        if (clsLoadClass == null) {
            log("番茄侧配置视图没找到 " + str + "（换名了，正常）");
            return;
        }
        String[] strArr = {"a", "c", "d", "isReaderAdAvailable"};
        int iHookAllByName = 0;
        for (int i = 0; i < 4; i++) {
            iHookAllByName += HookKit.hookAllByName(clsLoadClass, strArr[i], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda1
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }, true);
        }
        String[] strArr2 = {"b", "e"};
        int iHookAllByName2 = 0;
        for (int i2 = 0; i2 < 2; i2++) {
            iHookAllByName2 += HookKit.hookAllByName(clsLoadClass, strArr2[i2], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda2
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }, true);
        }
        log("番茄侧配置视图 " + clsLoadClass.getName() + "：无参判权 x" + iHookAllByName + "、位置判权 x" + iHookAllByName2 + " → false");
    }

    private static void hookBanner(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, BANNER_UTIL);
        if (clsLoadClass == null) {
            log("横幅配置工具没找到 com.dragon.read.ad.banner.manager.BannerAdConfigUtil");
        } else {
            log("阅读页横幅 " + clsLoadClass.getName() + "：enableBanner->false=" + HookKit.hookBeforeExact(clsLoadClass, "enableBanner", new Class[0], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda9
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }) + " canRequestBanner->false=" + HookKit.hookBeforeExact(clsLoadClass, "canRequestBanner", new Class[0], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda10
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }) + " a()->false=" + HookKit.hookBeforeExact(clsLoadClass, "a", new Class[0], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda11
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }) + " reachMaxCloseCnt->true=" + HookKit.hookBeforeExact(clsLoadClass, "reachMaxCloseCnt", new Class[0], new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda12
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }));
        }
        Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, BANNER_NATURAL);
        if (clsLoadClass2 == null) {
            log("自然流量横幅请求器没找到 com.dragon.read.ad.banner.manager.ReaderNaturalFlowBannerRequestManager");
        } else {
            log("自然流量横幅请求器 " + clsLoadClass2.getName() + "#requestReaderNaturalFlowBannerIfNeed x" + HookKit.hookAllByName(clsLoadClass2, "requestReaderNaturalFlowBannerIfNeed", new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda13
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.skip();
                }
            }, true) + " → 不发起请求");
        }
    }

    private static void hookAudioAd(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, AUDIO_AD);
        if (clsLoadClass != null) {
            log("听书广告服务 " + clsLoadClass.getName() + "：贴片 x" + HookKit.hookAllByName(clsLoadClass, "enableRequestAudioPatchAd", new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda14
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }, true) + " / 信息流 x" + HookKit.hookAllByName(clsLoadClass, "enableRequestAudioInfoFlowAd", new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda15
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.FALSE);
                }
            }, true) + " → false");
        } else {
            log("听书广告服务没找到 com.dragon.read.ad.banner.impl.HongguoAudioAdServiceImpl");
        }
        Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, AUDIO_DYN);
        if (clsLoadClass2 != null) {
            log("听书动态广告 " + clsLoadClass2.getName() + "#preloadLynxViewReal x" + HookKit.hookAllByName(clsLoadClass2, "preloadLynxViewReal", new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda16
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.skip();
                }
            }, true) + " → 不预加载");
        } else {
            log("听书动态广告没找到 com.dragon.read.ad.audioad.DynamicAdServiceImpl（换名了，正常）");
        }
    }

    private static void hookSplashAd(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, NS_AD);
        if (clsLoadClass == null) {
            log("开屏·入口没找到 com.dragon.read.component.biz.impl.NsAdImpl");
        } else {
            log("开屏·入口 " + clsLoadClass.getName() + "#openOpeningScreenAdActivity x" + HookKit.hookBeforeExact(clsLoadClass, "openOpeningScreenAdActivity", new Class[]{Context.class, Object.class}, new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda3
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    AdGate.lambda$hookSplashAd$14(chain);
                }
            }));
        }
        Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, OPENING_SCREEN_ACT);
        if (clsLoadClass2 == null) {
            log("开屏·Activity 没找到 com.dragon.read.ad.openingscreenad.OpeningScreenADActivity");
            return;
        }
        String[] strArr = {"showNaturalAdView", "showBrandAdView", "showImcSplashView"};
        int iHookAllByName = 0;
        for (int i = 0; i < 3; i++) {
            final String str = strArr[i];
            iHookAllByName += HookKit.hookAllByName(clsLoadClass2, str, new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda4
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    AdGate.lambda$hookSplashAd$15(str, chain);
                }
            }, true);
        }
        log("开屏·展示层 " + clsLoadClass2.getName() + "#showXxx x" + iHookAllByName + "（自然/品牌/IMC）");
    }

    static /* synthetic */ void lambda$hookSplashAd$14(HookKit.Chain chain) {
        int i = sSplashHits;
        sSplashHits = i + 1;
        if (i < 10) {
            logKeep("开屏广告：openOpeningScreenAdActivity → 跳过（不启动开屏页）");
        }
        chain.skip();
    }

    static /* synthetic */ void lambda$hookSplashAd$15(String str, HookKit.Chain chain) {
        int i = sShowHits;
        sShowHits = i + 1;
        if (i < 10) {
            logKeep("开屏广告：展示层 " + str + " → 跳过");
        }
        chain.skip();
    }

    private static void hookReaderAd(ClassLoader classLoader) {
        hookCanRetain(HookKit.loadClass(classLoader, NS_UTILS_DEPEND), "组件实现");
        hookCanRetain(HookKit.loadClass(classLoader, NS_AD), "广告API实现");
    }

    private static void hookCanRetain(Class<?> cls, String str) {
        if (cls == null) {
            log("阅读器广告判定没找到（" + str + "）");
        } else {
            log("阅读器广告判定 " + cls.getName() + "（" + str + "）#canRetain x" + HookKit.hookAllByName(cls, "canRetain", new HookKit.Before() { // from class: com.hgdj.mod.AdGate$$ExternalSyntheticLambda8
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    AdGate.lambda$hookCanRetain$16(chain);
                }
            }, true) + " → false");
        }
    }

    static /* synthetic */ void lambda$hookCanRetain$16(HookKit.Chain chain) {
        int i = sReaderAdHits;
        sReaderAdHits = i + 1;
        if (i < 10) {
            logKeep("阅读器广告：canRetain → false（不保留广告行）");
        }
        chain.setResult(Boolean.FALSE);
    }

    private static Field fieldOf(Class<?> cls, String str) {
        while (cls != null) {
            try {
                return cls.getDeclaredField(str);
            } catch (Throwable th) {
                try {
                    cls = cls.getSuperclass();
                } catch (Throwable th2) {
                    return null;
                }
            }
        }
        return null;
    }
}
