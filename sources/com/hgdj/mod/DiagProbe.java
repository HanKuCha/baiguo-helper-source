package com.hgdj.mod;

import android.app.Activity;
import android.os.Build;
import android.os.Process;
import java.io.File;
import java.util.List;


public final class DiagProbe {
    public static final String NAME = "DiagnosticProbe";

    private DiagProbe() {
    }

    public static void install(ClassLoader classLoader) {
        HookKit.log(Config.TAG, "[探针] 开始安装，进程=" + Process.myPid() + " sdk=" + Build.VERSION.SDK_INT + " abi=" + (Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "?"));
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "android.app.Application");
            if (clsLoadClass != null) {
                HookKit.hookAfter(clsLoadClass, "onCreate", new HookKit.After() { // from class: com.hgdj.mod.DiagProbe$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        HookKit.log(Config.TAG, "[探针] Application.onCreate 命中: " + (obj == null ? "?" : obj.getClass().getName()));
                    }
                });
            }
        } catch (Throwable th) {
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "android.app.Activity");
            if (clsLoadClass2 != null) {
                HookKit.hookAfter(clsLoadClass2, "onResume", new HookKit.After() { // from class: com.hgdj.mod.DiagProbe$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        DiagProbe.lambda$install$1(obj, obj2, list);
                    }
                });
            }
        } catch (Throwable th2) {
        }
        String[] strArr = {"com.dragon.read.component.shortvideo.impl.ShortSeriesActivity", "com.dragon.read.component.shortvideo.impl.shortserieslayer.speed.VideoGestureDetectLayout", "com.dragon.read.component.shortvideo.impl.view.ContainerTouchListenView", "com.dragon.read.ad.feeddraw.FeedDrawAdManager", "com.dragon.read.goldcoinbox.pendant.video.f1", "com.dragon.read.pages.main.m"};
        for (int i = 0; i < 6; i++) {
            String str = strArr[i];
            HookKit.log(Config.TAG, "[探针] 类存在性 " + (HookKit.loadClass(classLoader, str) != null ? "OK  " : "MISS") + " " + str);
        }
        try {
            ConfigIO.init(null);
            HookKit.log(Config.TAG, "[探针] 配置路径 = " + ConfigIO.path() + " 可写=" + new File(ConfigIO.path()).getParentFile().canWrite());
        } catch (Throwable th3) {
        }
        HookKit.log(Config.TAG, "[探针] 安装完成");
    }

    static /* synthetic */ void lambda$install$1(Object obj, Object obj2, List list) {
        if (obj instanceof Activity) {
            HookKit.log(Config.TAG, "[探针] onResume: " + obj.getClass().getName());
        }
    }
}
