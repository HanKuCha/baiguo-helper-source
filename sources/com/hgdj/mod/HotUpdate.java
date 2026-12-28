package com.hgdj.mod;

import java.util.Map;


public final class HotUpdate {
    private static final String APP_CFG = "com.dragon.read.base.hotfix.ReparoHotFixInitServiceImpl$c";
    public static final String NAME = "HotUpdate";
    private static volatile int sHits;
    private static final String APP_SVC = "com.dragon.read.base.hotfix.ReparoHotFixInitServiceImpl";
    private static final String LIB_CFG = "com.bytedance.reparo.IReparoConfig";
    private static final String LIB_FACADE = "com.bytedance.reparo.g";
    private static final String[] KNOWN_CLASS_NAMES = {APP_SVC, LIB_CFG, LIB_FACADE};
    private static volatile int sFlag = -1;
    private static final StringBuilder SUM = new StringBuilder();

    private HotUpdate() {
    }

    private static void log(String str) {
        RemoveFeedVideoAds.adLog(NAME, str, true);
    }

    private static void qlog(String str) {
        RemoveFeedVideoAds.insQuiet(NAME, str);
    }

    private static String dyn(String str, String str2) {
        try {
            return ClassScanner.pick(str, str2);
        } catch (Throwable th) {
            return str2;
        }
    }

    
    static boolean enabled() {
        int i = sFlag;
        if (i >= 0) {
            return i == 1;
        }
        try {
            Map<String, String> all = ConfigIO.readAll();
            if (all != null && !all.isEmpty()) {
                boolean z = ConfigIO.getBoolean(all, Config.KEY_HOTFIX, Config.def(Config.KEY_HOTFIX));
                sFlag = z ? 1 : 0;
                return z;
            }
            return Config.def(Config.KEY_HOTFIX);
        } catch (Throwable th) {
            return false;
        }
    }

    static void resetCache() {
        sFlag = -1;
    }

    static String label() {
        return enabled() ? "已禁用热更新" : "未禁用（放行）";
    }

    static void setEnabled(boolean z) {
        try {
            ConfigIO.put(Config.KEY_HOTFIX, z);
            sFlag = -1;
        } catch (Throwable th) {
            log("写热更新开关失败 " + th);
        }
    }

    private static void hit(String str) {
        if (sHits < 40) {
            sHits++;
            log(str);
        }
    }

    public static void install(ClassLoader classLoader) {
        if (!enabled()) {
            log("禁用热更新：开关是关的，放行红果热更新（本次不挂任何拦截）");
            return;
        }
        String strDyn = dyn("hotfix.svc", APP_SVC);
        String strDyn2 = dyn("hotfix.cfg", APP_CFG);
        String strDyn3 = dyn("hotfix.base", LIB_CFG);
        String strDyn4 = dyn("hotfix.facade", LIB_FACADE);
        RemoveFeedVideoAds.coreQuiet(NAME, "类名定位：svc=" + strDyn + " / cfg=" + strDyn2 + " / base=" + strDyn3 + " / facade=" + strDyn4);
        int i = 0;
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, strDyn);
            if (clsLoadClass == null) {
                qlog("没找到热修入口（动态定位也没命中）：" + strDyn);
            } else {
                HookKit.hookBefore(clsLoadClass, "loadRemotePatch", new HookKit.Before() { // from class: com.hgdj.mod.HotUpdate$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HotUpdate.lambda$install$0(chain);
                    }
                });
                i = 1;
                qlog("已挂：红果热修·远程补丁拉取 " + strDyn + "#loadRemotePatch");
                app(SUM, "loadRemotePatch");
            }
        } catch (Throwable th) {
            qlog("loadRemotePatch 挂载失败：" + th);
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, strDyn2);
            if (clsLoadClass2 == null) {
                qlog("没找到热修配置（动态定位也没命中）：" + strDyn2);
            } else {
                HookKit.hookBefore(clsLoadClass2, "enable", new HookKit.Before() { // from class: com.hgdj.mod.HotUpdate$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HotUpdate.lambda$install$1(chain);
                    }
                });
                i++;
                qlog("已挂：Reparo 启用判定 " + strDyn2 + "#enable → false");
                app(SUM, "enable→false");
            }
        } catch (Throwable th2) {
            qlog("热修配置 enable 挂载失败：" + th2);
        }
        try {
            Class<?> clsLoadClass3 = HookKit.loadClass(classLoader, strDyn3);
            if (clsLoadClass3 == null) {
                qlog("没找到 " + strDyn3 + "（Reparo 配置基类）");
            } else {
                HookKit.hookBefore(clsLoadClass3, "autoFetchPatch", new HookKit.Before() { // from class: com.hgdj.mod.HotUpdate$$ExternalSyntheticLambda2
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HotUpdate.lambda$install$2(chain);
                    }
                });
                i++;
                qlog("已挂：Reparo 自动拉补丁 " + strDyn3 + "#autoFetchPatch → false");
                app(SUM, "autoFetchPatch→false");
            }
        } catch (Throwable th3) {
            qlog("autoFetchPatch 挂载失败：" + th3);
        }
        try {
            Class<?> clsLoadClass4 = HookKit.loadClass(classLoader, strDyn4);
            if (clsLoadClass4 == null) {
                qlog("没找到 " + strDyn4 + "（Reparo 门面：动态特征匹配也没命中 → 上面 ①②③ 仍然有效）");
            } else {
                HookKit.hookBefore(clsLoadClass4, "e", new HookKit.Before() { // from class: com.hgdj.mod.HotUpdate$$ExternalSyntheticLambda3
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        HotUpdate.lambda$install$3(chain);
                    }
                });
                i++;
                qlog("已挂：Reparo 检查/下载补丁 " + strDyn4 + "#e");
                app(SUM, "g.e");
            }
        } catch (Throwable th4) {
            qlog("Reparo 门面挂载失败：" + th4);
        }
        RemoveFeedVideoAds.insDone(NAME, "成功 " + i + "/4（" + ((Object) SUM) + "，开关改动重启红果后生效）");
        RemoveFeedVideoAds.coreQuiet(NAME, "挂载完成：成功 " + i + "/4（开关改动重启红果后生效）");
    }

    static /* synthetic */ void lambda$install$0(HookKit.Chain chain) {
        if (enabled()) {
            chain.skip();
            hit("已拦：红果热修·远程补丁拉取（loadRemotePatch）");
        }
    }

    static /* synthetic */ void lambda$install$1(HookKit.Chain chain) {
        if (enabled()) {
            chain.skipWith(Boolean.FALSE);
            hit("已拦：Reparo 启用判定（enable → false）");
        }
    }

    static /* synthetic */ void lambda$install$2(HookKit.Chain chain) {
        if (enabled()) {
            chain.skipWith(Boolean.FALSE);
            hit("已拦：Reparo 自动拉补丁（autoFetchPatch → false）");
        }
    }

    static /* synthetic */ void lambda$install$3(HookKit.Chain chain) {
        if (enabled()) {
            chain.skip();
            hit("已拦：Reparo 检查/下载补丁（g.e）");
        }
    }

    private static void app(StringBuilder sb, String str) {
        try {
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append(str);
        } catch (Throwable th) {
        }
    }
}
