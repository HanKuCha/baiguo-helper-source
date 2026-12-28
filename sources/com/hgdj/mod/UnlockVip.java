package com.hgdj.mod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;


public final class UnlockVip {
    private static final String IFACE_HT4 = "ht4.b";
    private static final String KNOWN_HT4_IMPL = "t75.b";
    private static final String KNOWN_PAYCMD = "w65.c";
    private static final String KNOWN_PAYMGR = "ma4.q3";
    private static final String MGR = "com.dragon.read.component.biz.impl.NsVipImpl";
    public static final String NAME = "UnlockVip";
    private static final String PM = "com.dragon.read.component.biz.impl.privilege.PrivilegeManager";

    private UnlockVip() {
    }

    public static void install(ClassLoader classLoader) {
        hookNsVipImpl(classLoader);
        hookUserName(classLoader);
        hookPrivilegeManager(classLoader);
        hookShortSeriesPayGate(classLoader);
        hookTrialDataFlags(classLoader);
    }

    private static void hookNsVipImpl(ClassLoader classLoader) {
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, MGR);
        if (clsLoadClass == null) {
            HookKit.log("[解VIP] 未找到 NsVipImpl，可能版本不匹配");
            return;
        }
        HookKit.log("[解VIP] 找到 " + clsLoadClass);
        HookKit.log("[解VIP] 已拦截 isVip=" + HookKit.hookAllByName(clsLoadClass, "isVip", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda2
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " isAnyVip=" + HookKit.hookAllByName(clsLoadClass, "isAnyVip", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda3
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " isVipEnable=" + HookKit.hookAllByName(clsLoadClass, "isVipEnable", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda4
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " isNormalUser=" + HookKit.hookAllByName(clsLoadClass, "isNormalUser", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda5
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.FALSE);
            }
        }) + " canReadPaidBook=" + HookKit.hookAllByName(clsLoadClass, "canReadPaidBook", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda6
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " canListenPaidBook=" + HookKit.hookAllByName(clsLoadClass, "canListenPaidBook", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda7
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " canReadPaidBookEnhance=" + HookKit.hookAllByName(clsLoadClass, "canReadPaidBookEnhance", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda8
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }) + " audioIsPubPay=" + HookKit.hookAllByName(clsLoadClass, "audioIsPubPay", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda9
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.FALSE);
            }
        }));
    }

    private static void hookPrivilegeManager(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, PM);
            if (clsLoadClass == null) {
                HookKit.log("[解VIP] 未找到 PrivilegeManager");
                return;
            }
            HookKit.log("[解VIP] PrivilegeManager: isVip=" + HookKit.hookAllByName(clsLoadClass, "isVip", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda18
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " isAnyVip=" + HookKit.hookAllByName(clsLoadClass, "isAnyVip", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda24
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " hasReadPaidBookPrivilege=" + HookKit.hookAllByName(clsLoadClass, "hasReadPaidBookPrivilege", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda25
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " isNoAd=" + HookKit.hookAllByName(clsLoadClass, "isNoAd", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda26
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " isForeverNoAd=" + HookKit.hookAllByName(clsLoadClass, "isForeverNoAd", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda27
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " isFakeVipActive=" + HookKit.hookAllByName(clsLoadClass, "isFakeVipActive", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda28
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " isBookAdFree=" + HookKit.hookAllByName(clsLoadClass, "isBookAdFree", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda29
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(1);
                }
            }) + " | ★hasVipShortSeriesPrivilege=" + HookKit.hookAllByName(clsLoadClass, "hasVipShortSeriesPrivilege", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda30
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " noAd=" + HookKit.hookAllByName(clsLoadClass, "hasNoAdPrivilege", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda31
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + "/" + HookKit.hookAllByName(clsLoadClass, "hasNoAdFollAllScene", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda32
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + "/" + HookKit.hookAllByName(clsLoadClass, "hasNoAdForShortSeries", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda19
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + "/" + HookKit.hookAllByName(clsLoadClass, "hasNoAdReadConsumptionPrivilege", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda20
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " fansSticker=" + HookKit.hookAllByName(clsLoadClass, "isHasFansStickerPrivilege", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda21
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " adVip=" + HookKit.hookAllByName(clsLoadClass, "adVipAvailable", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda22
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }) + " | native hasPrivilege(String)=" + HookKit.hookBeforeExact(clsLoadClass, "hasPrivilege", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda23
                @Override // com.hgdj.mod.HookKit.Before
                public final void call(HookKit.Chain chain) {
                    chain.setResult(Boolean.TRUE);
                }
            }));
        } catch (Throwable th) {
            HookKit.log("[解VIP] PrivilegeManager hook 失败 " + th);
        }
    }

    private static void hookShortSeriesPayGate(final ClassLoader classLoader) {
        boolean zHookBeforeExact;
        boolean zHookBeforeExact2;
        String str = KNOWN_PAYCMD;
        String str2 = KNOWN_PAYMGR;
        Class<?> clsLoadClass = HookKit.loadClass(classLoader, KNOWN_HT4_IMPL);
        if (isHt4Impl(clsLoadClass)) {
            hookHt4Impl(clsLoadClass, "已知名");
        } else {
            HookKit.log("[解VIP] 已知名 t75.b 不是 ht4.b 实现 → 后台走结构特征查找");
            try {
                new Thread(new Runnable() { // from class: com.hgdj.mod.UnlockVip.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Class clsFindByTrait = UnlockVip.findByTrait(classLoader);
                            if (clsFindByTrait != null) {
                                UnlockVip.hookHt4Impl(clsFindByTrait, "动态：全表特征匹配");
                            } else {
                                HookKit.log("[解VIP] 未找到 ht4.b 实现（短剧付费物料判定），仅靠已知短名兜底");
                            }
                        } catch (Throwable th) {
                            HookKit.log("[解VIP] 结构特征查找异常（已吞） " + th);
                        }
                    }
                }, "hgdj-ht4-find").start();
            } catch (Throwable th) {
                HookKit.log("[解VIP] 起后台查找线程失败（已吞） " + th);
            }
        }
        try {
            String strPick = ClassScanner.pick("vip.paymgr", KNOWN_PAYMGR);
            if (strPick != null && !strPick.isEmpty()) {
                str2 = strPick;
            }
        } catch (Throwable th2) {
        }
        try {
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, str2);
            if (clsLoadClass2 != null) {
                boolean zHookBeforeExact3 = HookKit.hookBeforeExact(clsLoadClass2, "l", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda10
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        chain.setResult(Boolean.FALSE);
                    }
                });
                Class<?> clsLoadClass3 = HookKit.loadClass(classLoader, "com.dragon.read.rpc.model.VideoPayInfo");
                if (clsLoadClass3 == null) {
                    zHookBeforeExact = false;
                    zHookBeforeExact2 = false;
                } else {
                    zHookBeforeExact2 = HookKit.hookBeforeExact(clsLoadClass2, "k", new Class[]{clsLoadClass3}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda11
                        @Override // com.hgdj.mod.HookKit.Before
                        public final void call(HookKit.Chain chain) {
                            chain.setResult(Boolean.FALSE);
                        }
                    });
                    zHookBeforeExact = HookKit.hookBeforeExact(clsLoadClass2, "j", new Class[]{clsLoadClass3}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda12
                        @Override // com.hgdj.mod.HookKit.Before
                        public final void call(HookKit.Chain chain) {
                            chain.setResult(Boolean.FALSE);
                        }
                    });
                }
                HookKit.log("[解VIP] 短剧付费管理器 " + clsLoadClass2.getName() + "：l(String)->false=" + zHookBeforeExact3 + " k(pay)->false=" + zHookBeforeExact2 + " j(pay)->false=" + zHookBeforeExact);
            } else {
                HookKit.log("[解VIP] 未找到 ma4.q3（短剧付费管理器）");
            }
        } catch (Throwable th3) {
            HookKit.log("[解VIP] 短剧付费管理器 hook 失败（已吞） " + th3);
        }
        try {
            String strPick2 = ClassScanner.pick("vip.paycmd", KNOWN_PAYCMD);
            if (strPick2 != null && !strPick2.isEmpty()) {
                str = strPick2;
            }
        } catch (Throwable th4) {
        }
        try {
            Class<?> clsLoadClass4 = HookKit.loadClass(classLoader, str);
            if (clsLoadClass4 != null) {
                HookKit.log("[解VIP] 短剧付费判定 " + clsLoadClass4.getName() + "：a(String,String)->false=" + HookKit.hookBeforeExact(clsLoadClass4, "a", new Class[]{String.class, String.class}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda13
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        chain.setResult(Boolean.FALSE);
                    }
                }));
            } else {
                HookKit.log("[解VIP] 未找到 " + str + "（短剧付费判定）");
            }
        } catch (Throwable th5) {
            HookKit.log("[解VIP] 短剧付费判定 hook 失败（已吞） " + th5);
        }
    }

    
    public static void hookHt4Impl(Class<?> cls, String str) {
        if (cls == null) {
            return;
        }
        HookKit.log("[解VIP] 短剧付费物料判定 " + cls.getName() + "（" + str + "）：a(String)->false=" + HookKit.hookBeforeExact(cls, "a", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda16
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.FALSE);
            }
        }) + " d(String)->true=" + HookKit.hookBeforeExact(cls, "d", new Class[]{String.class}, new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda17
            @Override // com.hgdj.mod.HookKit.Before
            public final void call(HookKit.Chain chain) {
                chain.setResult(Boolean.TRUE);
            }
        }));
    }

    private static boolean isHt4Impl(Class<?> cls) {
        if (cls == null) {
            return false;
        }
        try {
            return !cls.isInterface() && !Modifier.isAbstract(cls.getModifiers()) && cls.getDeclaredMethod("a", String.class).getReturnType() == Boolean.TYPE && cls.getDeclaredMethod("d", String.class).getReturnType() == Boolean.class;
        } catch (Throwable th) {
            return false;
        }
    }

    
    public static Class<?> findByTrait(ClassLoader classLoader) {
        int iLastIndexOf;
        try {
            List<String> listClassNames = ClassScanner.classNames(classLoader);
            if (listClassNames == null || listClassNames.isEmpty()) {
                return null;
            }
            int i = 0;
            for (String str : listClassNames) {
                if (str != null && (iLastIndexOf = str.lastIndexOf(46)) > 0 && str.substring(iLastIndexOf + 1).length() <= 3 && str.indexOf(36) < 0) {
                    String strSubstring = str.substring(0, iLastIndexOf);
                    if (strSubstring.length() <= 8 && !strSubstring.startsWith("android.") && !strSubstring.startsWith("androidx.") && !strSubstring.startsWith("java.") && !strSubstring.startsWith("kotlin.") && !strSubstring.startsWith("com.") && !strSubstring.startsWith("io.") && !strSubstring.startsWith("org.")) {
                        int i2 = i + 1;
                        if (i > 4000) {
                            i = i2;
                            break;
                        }
                        Class<?> clsLoadClass = HookKit.loadClass(classLoader, str);
                        if (isHt4Impl(clsLoadClass)) {
                            HookKit.log("[解VIP] 结构特征命中 ht4.b 实现 -> " + str + "（检查 " + i2 + " 个候选）");
                            return clsLoadClass;
                        }
                        i = i2;
                    }
                }
            }
            HookKit.log("[解VIP] 结构特征匹配 ht4.b 实现：检查 " + i + " 个候选类，未命中");
            return null;
        } catch (Throwable th) {
            HookKit.log("[解VIP] 枚举类名失败 " + th);
            return null;
        }
    }

    private static void hookTrialDataFlags(ClassLoader classLoader) {
        String[][] strArr = {new String[]{"com.dragon.read.rpc.model.EpisodeInfo", "isPreviewMaterial"}, new String[]{"com.dragon.read.rpc.model.EpisodeInfo", "needUnlock"}, new String[]{"seriessdk.com.dragon.read.saas.rpc.model.EpisodeInfo", "isPreviewMaterial"}, new String[]{"seriessdk.com.dragon.read.saas.rpc.model.EpisodeInfo", "needUnlock"}, new String[]{"com.dragon.read.rpc.model.VideoData", "isPreviewMaterial"}, new String[]{"readersaas.com.dragon.read.saas.rpc.model.VideoData", "isPreviewMaterial"}, new String[]{"com.dragon.read.rpc.model.SaaSVideoModelData", "isTrialVideo"}, new String[]{"seriessdk.com.dragon.read.saas.rpc.model.SaaSVideoModelData", "isTrialVideo"}, new String[]{"com.dragon.read.rpc.model.VideoModelData", "isTrialVideo"}, new String[]{"seriessdk.com.dragon.read.saas.rpc.model.VideoModelData", "isTrialVideo"}, new String[]{"com.dragon.read.rpc.model.VideoPayInfo", "paid"}};
        int i = 0;
        for (int i2 = 0; i2 < 11; i2++) {
            String[] strArr2 = strArr[i2];
            try {
                Class<?> clsLoadClass = HookKit.loadClass(classLoader, strArr2[0]);
                if (clsLoadClass != null) {
                    final String str = strArr2[1];
                    HookKit.hookAllConstructors(clsLoadClass, new HookKit.After() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda14
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            UnlockVip.zeroField(obj, str);
                        }
                    });
                    i++;
                }
            } catch (Throwable th) {
            }
        }
        String[][] strArr3 = {new String[]{"com.dragon.read.rpc.model.EpisodeInfo", "trialDuration"}, new String[]{"seriessdk.com.dragon.read.saas.rpc.model.EpisodeInfo", "trialDuration"}, new String[]{"com.dragon.read.component.shortvideo.data.saas.video.SaasVideoData", "trialDuration"}, new String[]{"com.dragon.read.component.shortvideo.data.saas.rpcmodel.SaasVideoDirectoryItem", "trialDuration"}};
        for (int i3 = 0; i3 < 4; i3++) {
            String[] strArr4 = strArr3[i3];
            try {
                Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, strArr4[0]);
                if (clsLoadClass2 != null) {
                    final String str2 = strArr4[1];
                    HookKit.hookAllConstructors(clsLoadClass2, new HookKit.After() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda15
                        @Override // com.hgdj.mod.HookKit.After
                        public final void call(Object obj, Object obj2, List list) {
                            UnlockVip.zeroField(obj, str2);
                        }
                    });
                    i++;
                }
            } catch (Throwable th2) {
            }
        }
        HookKit.log("[解VIP] 试看数据字段清零已装，命中类 " + i + " 个");
    }

    
    public static void zeroField(Object obj, String str) {
        if (obj == null) {
            return;
        }
        try {
            Class<?> superclass = obj.getClass();
            Field declaredField = null;
            while (superclass != null && declaredField == null) {
                try {
                    declaredField = superclass.getDeclaredField(str);
                } catch (NoSuchFieldException e) {
                    superclass = superclass.getSuperclass();
                }
            }
            if (declaredField == null) {
                return;
            }
            declaredField.setAccessible(true);
            Class<?> type = declaredField.getType();
            if (type == Boolean.TYPE) {
                if (declaredField.getBoolean(obj)) {
                    declaredField.setBoolean(obj, false);
                }
            } else if (type == Long.TYPE) {
                if (declaredField.getLong(obj) != 0) {
                    declaredField.setLong(obj, 0L);
                }
            } else if (type == Integer.TYPE) {
                if (declaredField.getInt(obj) != 0) {
                    declaredField.setInt(obj, 0);
                }
            } else if (type == List.class) {
                declaredField.set(obj, null);
            }
        } catch (Throwable th) {
        }
    }

    private static void hookUserName(ClassLoader classLoader) {
        try {
            Class<?> clsLoadClass = HookKit.loadClass(classLoader, "com.dragon.read.user.AcctManager");
            if (clsLoadClass != null) {
                HookKit.log("[解VIP] AcctManager.getUserName x" + HookKit.hookAllByName(clsLoadClass, "getUserName", new HookKit.Before() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda0
                    @Override // com.hgdj.mod.HookKit.Before
                    public final void call(HookKit.Chain chain) {
                        chain.setResult(Config.USERNAME_TO_FIX);
                    }
                }) + " -> " + Config.USERNAME_TO_FIX);
            } else {
                HookKit.log("[解VIP] 未找到 AcctManager");
            }
            Class<?> clsLoadClass2 = HookKit.loadClass(classLoader, "com.dragon.read.user.AcctManager$AcctUserModel");
            if (clsLoadClass2 != null) {
                HookKit.hookAllConstructors(clsLoadClass2, new HookKit.After() { // from class: com.hgdj.mod.UnlockVip$$ExternalSyntheticLambda1
                    @Override // com.hgdj.mod.HookKit.After
                    public final void call(Object obj, Object obj2, List list) {
                        UnlockVip.lambda$hookUserName$32(obj, obj2, list);
                    }
                });
                HookKit.log("[解VIP] AcctUserModel 构造器改写已挂 -> yang_ning");
            }
        } catch (Throwable th) {
            HookKit.log("[解VIP] 用户名 hook 失败 " + th);
        }
    }

    static /* synthetic */ void lambda$hookUserName$32(Object obj, Object obj2, List list) {
        Field field;
        try {
            try {
                field = obj.getClass().getDeclaredField("userName");
            } catch (NoSuchFieldException e) {
                field = obj.getClass().getField("userName");
            }
            if (field != null) {
                field.setAccessible(true);
                field.set(obj, Config.USERNAME_TO_FIX);
            }
        } catch (Throwable th) {
        }
    }
}
