package com.hgdj.mod;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;


public class RemoveFeedVideoAds {
    private static final String AD_LOG_FILE = "/sdcard/Android/media/com.phoenix.read/hgdj_ad.log";
    private static final long AD_LOG_MAX = 262144;
    private static final String CORE_LOG_FILE = "/sdcard/Android/media/com.phoenix.read/hgdj_core.log";
    private static final long CORE_LOG_MAX = 16384;
    private static final int DEDUP_MAX = 256;
    private static final String EC_BIZ = "com.dragon.read.component.shortvideo.impl.sameproduct.aiseed.EcomAiProductSeedingBiz";
    private static final String EC_CARD = "y35.e";
    private static final String EC_CFG = "com.dragon.read.component.shortvideo.impl.sameproduct.config.IShoppingFeed$$Impl";
    private static final String LYNX_HOLDER = "com.dragon.read.component.biz.impl.holder.LynxCardHolder";
    public static final String NAME = "RemoveFeedVideoAds";
    private static final String NS_AD_PROVIDER = "com.dragon.read.nonstandard.ad.adapter.KmpSeriesNonStandardAdDataProvider";
    private static final String OLD_MGR = "com.dragon.read.ad.feeddraw.FeedDrawAdManager";
    private static final String PATCH_CFG_IFACE = "com.dragon.read.base.ssconfig.settings.interfaces.ISeriesPatchAdConfig";
    private static final String PATCH_VIEW = "com.dragon.read.component.shortvideo.impl.inject.view.l4";
    private static final String SERIES_ACT = "com.dragon.read.component.shortvideo.impl.ShortSeriesActivity";
    private static volatile int cardLogged;
    private static volatile int cfgLogged;
    private static volatile int ecCfgKilled;
    private static volatile boolean inSeries;
    private static volatile int nsLogged;
    private static volatile int patchShown;
    private static final ConcurrentLinkedQueue<String> SUMMARY = new ConcurrentLinkedQueue<>();
    private static final SimpleDateFormat SDF = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US);
    private static final LinkedHashSet<String> DEDUP = new LinkedHashSet<>();

    public static void install(ClassLoader classLoader) {
        adLogQuiet(NAME, "==== 广告拦截装载开始（模块 v4.9 / code 409）====");
        installOldFeedAd(classLoader);
        installPatchConfig(classLoader);
        installPatchView(classLoader);
        installEcomAd(classLoader);
        installCardPageBlock(classLoader);
        installNonStandardAdBlock(classLoader);
        adLog("广告拦截装载完成：" + installSummary(), true);
    }

    static void note(String str) {
        try {
            ConcurrentLinkedQueue<String> concurrentLinkedQueue = SUMMARY;
            if (concurrentLinkedQueue.size() < 40) {
                concurrentLinkedQueue.add(str);
            }
        } catch (Throwable th) {
        }
    }

    static void insLog(String str) {
        note(str);
        adLogQuiet(NAME, str);
    }

    private static String installSummary() {
        StringBuilder sb = new StringBuilder();
        Iterator<String> it = SUMMARY.iterator();
        int i = 0;
        while (it.hasNext()) {
            int i2 = i + 1;
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(it.next());
            i = i2;
        }
        return sb.length() == 0 ? "（无）" : sb.toString();
    }

    private static void installOldFeedAd(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, OLD_MGR);
            if (clsLoadClass == null) {
                insLog("未找到老入口 FeedDrawAdManager（正常，本版本没有它也一样）");
            } else {
                insLog("老入口 getAd 已拦 x" + HookKit.hookAllByName(clsLoadClass, "getAd", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda12
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        chain.skipWith(null);
                    }
                }, false));
            }
        } catch (Throwable th) {
            insLog("老入口安装失败 " + th);
        }
    }

    private static void installPatchConfig(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.base.ssconfig.settings.interfaces.ISeriesPatchAdConfig$$Impl");
            if (clsLoadClass == null) {
                clsLoadClass = HookKit.loadClass(classLoader, PATCH_CFG_IFACE);
            }
            if (clsLoadClass == null) {
                insLog("未找到短剧贴片广告配置类，配置层跳过（还有展示层兜底）");
            } else {
                insLog("短剧贴片开关已接管 x" + HookKit.hookAllAfterByName(clsLoadClass, "getConfig", new HookKit.After() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        RemoveFeedVideoAds.disablePatchAd(obj2);
                    }
                }) + "（getConfig → enable=false）");
            }
        } catch (Throwable th) {
            insLog("配置层安装失败（还有展示层兜底） " + th);
        }
    }

    
    public static void disablePatchAd(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            Class<?> superclass = obj.getClass();
            Field declaredField = null;
            while (superclass != null && declaredField == null) {
                try {
                    declaredField = superclass.getDeclaredField("enable");
                } catch (Throwable th) {
                    superclass = superclass.getSuperclass();
                }
            }
            if (declaredField == null) {
                return;
            }
            declaredField.setAccessible(true);
            if (declaredField.getBoolean(obj)) {
                declaredField.setBoolean(obj, false);
                int i = cfgLogged;
                cfgLogged = i + 1;
                if (i == 0) {
                    adLog("短剧贴片广告开关 → false（配置层生效）", true);
                }
            }
        } catch (Throwable th2) {
            int i2 = cfgLogged;
            cfgLogged = i2 + 1;
            if (i2 == 0) {
                adLog("配置禁用失败，靠展示层兜底：" + th2, true);
            }
        }
    }

    private static void installPatchView(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, PATCH_VIEW);
            if (clsLoadClass == null) {
                insLog("未找到贴片广告展示口 com.dragon.read.component.shortvideo.impl.inject.view.l4（可能换名了）");
            } else {
                insLog("贴片广告展示口已拦 x" + HookKit.hookAllByName(clsLoadClass, "M0", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda5
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        RemoveFeedVideoAds.lambda$installPatchView$2(chain);
                    }
                }, true));
            }
        } catch (Throwable th) {
            insLog("展示层安装失败 " + th);
        }
    }

    static /* synthetic */ void lambda$installPatchView$2(HookKit.Chain chain) {
        int i = patchShown;
        patchShown = i + 1;
        if (i < 30) {
            adLog("拦下一次贴片广告展示", true);
        }
        chain.skip();
    }

    static void adLog(String str, boolean z) {
        adLog(NAME, str, z);
    }

    static String logPath() {
        return AD_LOG_FILE;
    }

    static void adLogQuiet(String str, String str2) {
        if (LogMode.adLog()) {
            try {
                HookKit.log(1, str + ": " + str2);
            } catch (Throwable th) {
            }
        }
    }

    static void adLogQuiet(String str, boolean z) {
        adLogQuiet(NAME, str);
    }

    static void insQuiet(String str, String str2) {
        adLogQuiet(str, str2);
    }

    static void insDone(String str, String str2) {
        adLog(str, "装载完成：" + str2, true);
    }

    static void adLog(String str, String str2, boolean z) {
        if (LogMode.adLog()) {
            try {
                HookKit.log(1, str + ": " + str2);
            } catch (Throwable th) {
            }
            if (z && !seen("A|" + str2)) {
                appendLine(AD_LOG_FILE, AD_LOG_MAX, stamp() + " " + str2 + "\n");
            }
        }
    }

    static void coreLog(String str, String str2) {
        try {
            HookKit.log(0, str + ": " + str2);
        } catch (Throwable th) {
        }
        if (seen("C|" + str + "|" + str2)) {
            return;
        }
        appendLine(CORE_LOG_FILE, CORE_LOG_MAX, stamp() + " [" + str + "] " + str2 + "\n");
    }

    static String coreLogPath() {
        return CORE_LOG_FILE;
    }

    static void coreQuiet(String str, String str2) {
        try {
            HookKit.log(0, str + ": " + str2);
        } catch (Throwable th) {
        }
    }

    private static String stamp() {
        String str;
        try {
            SimpleDateFormat simpleDateFormat = SDF;
            synchronized (simpleDateFormat) {
                str = simpleDateFormat.format(new Date());
            }
            return str;
        } catch (Throwable th) {
            return "??";
        }
    }

    private static boolean seen(String str) {
        try {
            LinkedHashSet<String> linkedHashSet = DEDUP;
            synchronized (linkedHashSet) {
                if (!linkedHashSet.add(str)) {
                    return true;
                }
                if (linkedHashSet.size() > DEDUP_MAX) {
                    linkedHashSet.clear();
                }
                return false;
            }
        } catch (Throwable th) {
            return false;
        }
    }

    private static void appendLine(String str, long j, String str2) {
        FileOutputStream fileOutputStream = null;
        try {
            try {
                File file = new File(str);
                if (file.exists() && file.length() > j) {
                    file.delete();
                }
                FileOutputStream fileOutputStream2 = new FileOutputStream(file, true);
                try {
                    fileOutputStream2.write(str2.getBytes("UTF-8"));
                    fileOutputStream2.flush();
                    fileOutputStream2.close();
                } catch (Throwable th) {
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream == null) {
                    } else {
                        fileOutputStream.close();
                    }
                }
            } catch (Throwable th2) {
            }
        } catch (Throwable th3) {
        }
    }

    
    
    
    
    
    
    
    
    
    private static void installEcomAd(ClassLoader classLoader) {
        ?? r4;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, EC_CFG);
            if (clsLoadClass == null) {
                insLog("[电商] 没找到 com.dragon.read.component.shortvideo.impl.sameproduct.config.IShoppingFeed$$Impl");
            } else {
                insLog("电商·配置口 x" + HookKit.hookAllAfterByName(clsLoadClass, "getConfig", new HookKit.After() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        RemoveFeedVideoAds.killShoppingFeed(obj2);
                    }
                }));
            }
        } catch (Throwable th) {
            insLog("电商·配置口失败 " + th);
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, EC_BIZ);
            if (clsLoadClass2 != null) {
                insLog("电商·拦截口 x" + HookKit.hookAllByName(clsLoadClass2, "D", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        RemoveFeedVideoAds.lambda$installEcomAd$4(chain);
                    }
                }, true));
                r4 = classLoader;
            } else {
                insLog("[电商] 没找到 com.dragon.read.component.shortvideo.impl.sameproduct.aiseed.EcomAiProductSeedingBiz");
                r4 = classLoader;
            }
        } catch (Throwable th2) {
            insLog("电商·拦截口失败 " + th2);
            r4 = classLoader;
        }
        try {
            classLoader = HookKit.loadClass(r4, EC_CARD);
            if (classLoader != 0) {
                insLog("电商·多商品面板已拦 onCreate x" + HookKit.hookAllByName(classLoader, "onCreate", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda3
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        RemoveFeedVideoAds.lambda$installEcomAd$5(chain);
                    }
                }, true) + " / onStart x" + HookKit.hookAllByName(classLoader, "onStart", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda4
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        RemoveFeedVideoAds.lambda$installEcomAd$6(chain);
                    }
                }, true));
                return;
            }
            insLog("[电商] 没找到多商品面板 y35.e（换名了，正常）");
        } catch (Throwable th3) {
            insLog("电商·多商品面板失败 " + th3);
        }
    }

    static /* synthetic */ void lambda$installEcomAd$4(HookKit.Chain chain) {
        adLog("[电商拦截] 拦下商品卡渲染 Biz.D", true);
        chain.skip();
    }

    static /* synthetic */ void lambda$installEcomAd$5(HookKit.Chain chain) {
        adLog("[电商拦截] 拦下 EComMultiProductPanel.onCreate（面板不初始化）", true);
        chain.skip();
    }

    static /* synthetic */ void lambda$installEcomAd$6(HookKit.Chain chain) {
        adLog("[电商拦截] 拦下 EComMultiProductPanel.onStart", true);
        chain.skip();
    }

    
    public static void killShoppingFeed(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            Class<?> cls = obj.getClass();
            Field fieldFieldOf = fieldOf(cls, "enableShoppingFeed");
            boolean z = false;
            if (fieldFieldOf != null) {
                fieldFieldOf.setAccessible(true);
                if (fieldFieldOf.getBoolean(obj)) {
                    fieldFieldOf.setBoolean(obj, false);
                    z = true;
                }
            }
            Field fieldFieldOf2 = fieldOf(cls, "lynxSchema");
            if (fieldFieldOf2 != null) {
                fieldFieldOf2.setAccessible(true);
                Object obj2 = fieldFieldOf2.get(obj);
                if ((obj2 instanceof String) && ((String) obj2).length() > 0) {
                    fieldFieldOf2.set(obj, Config.SPONSOR_CODE);
                    z = true;
                }
            }
            if (z) {
                int i = ecCfgKilled;
                ecCfgKilled = i + 1;
                if (i == 0) {
                    adLog("购物 Feed 配置已固定为「关闭 + 空 schema」", true);
                }
            }
        } catch (Throwable th) {
            adLog("购物 Feed 配置改写失败：" + th, true);
        }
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

    static boolean inSeries() {
        return inSeries;
    }

    
    
    
    
    
    
    
    
    
    private static void installCardPageBlock(ClassLoader classLoader) {
        ?? r4;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, SERIES_ACT);
            if (clsLoadClass == null) {
                insLog("没找到短剧播放页 com.dragon.read.component.shortvideo.impl.ShortSeriesActivity，卡片页拦截跳过");
                r4 = classLoader;
            } else {
                HookKit.hookAfter(clsLoadClass, "onResume", new HookKit.After() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda6
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        RemoveFeedVideoAds.inSeries = true;
                    }
                });
                HookKit.hookAfter(clsLoadClass, "onPause", new HookKit.After() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda7
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        RemoveFeedVideoAds.inSeries = false;
                    }
                });
                insLog("播放页闸门已挂（只在播放页里拦卡片页）");
                r4 = classLoader;
            }
        } catch (Throwable th) {
            insLog("播放页闸门失败 " + th);
            r4 = classLoader;
        }
        try {
            classLoader = HookKit.loadClass(r4, LYNX_HOLDER);
            if (classLoader == 0) {
                insLog("没找到卡片页 ViewHolder com.dragon.read.component.biz.impl.holder.LynxCardHolder");
                return;
            }
            insLog("卡片页拦截已挂 onBind x" + HookKit.hookAllByName(classLoader, "onBind", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda8
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    RemoveFeedVideoAds.lambda$installCardPageBlock$9(chain);
                }
            }, true) + " / h4 x" + HookKit.hookAllByName(classLoader, "h4", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda9
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    RemoveFeedVideoAds.lambda$installCardPageBlock$10(chain);
                }
            }, true));
        } catch (Throwable th2) {
            insLog("卡片页拦截失败 " + th2);
        }
    }

    static /* synthetic */ void lambda$installCardPageBlock$9(HookKit.Chain chain) {
        if (inSeries) {
            int i = cardLogged;
            cardLogged = i + 1;
            if (i < 40) {
                adLog("[卡片页拦截] 播放页里的 Lynx 卡片页：不绑定", true);
            }
            chain.skip();
        }
    }

    static /* synthetic */ void lambda$installCardPageBlock$10(HookKit.Chain chain) {
        if (inSeries) {
            chain.skip();
        }
    }

    private static void installNonStandardAdBlock(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, NS_AD_PROVIDER);
            if (clsLoadClass == null) {
                insLog("没找到非标广告适配器 com.dragon.read.nonstandard.ad.adapter.KmpSeriesNonStandardAdDataProvider");
                return;
            }
            insLog("非标广告拦截已挂 p x" + HookKit.hookAllByName(clsLoadClass, "p", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda10
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    RemoveFeedVideoAds.lambda$installNonStandardAdBlock$11(chain);
                }
            }, true) + " / D x" + HookKit.hookAllByName(clsLoadClass, "D", new HookKit.Before() { // from class: com.hgdj.mod.RemoveFeedVideoAds$$ExternalSyntheticLambda11
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    RemoveFeedVideoAds.lambda$installNonStandardAdBlock$12(chain);
                }
            }, true));
        } catch (Throwable th) {
            insLog("非标广告拦截失败 " + th);
        }
    }

    static /* synthetic */ void lambda$installNonStandardAdBlock$11(HookKit.Chain chain) {
        if (inSeries) {
            int i = nsLogged;
            nsLogged = i + 1;
            if (i < 40) {
                adLog("[非标广告拦截] 播放页里不渲染广告页（p(SaasVideoData,ViewGroup)）", true);
            }
            chain.skip();
        }
    }

    static /* synthetic */ void lambda$installNonStandardAdBlock$12(HookKit.Chain chain) {
        if (inSeries) {
            chain.skip();
        }
    }
}
