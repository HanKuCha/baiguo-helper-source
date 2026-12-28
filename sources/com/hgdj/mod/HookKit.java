package com.hgdj.mod;

import android.content.pm.ApplicationInfo;
import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;


public final class HookKit {
    private static XposedModule module;
    private static final ConcurrentHashMap<String, Class<?>> CLASS_CACHE = new ConcurrentHashMap<>();
    private static final Class<?> NULL_MARKER = HookKit.class;
    private static final Map<Class<?>, Method[]> METHOD_CACHE = Collections.synchronizedMap(new WeakHashMap());
    private static final Method[] EMPTY_METHODS = new Method[0];

    public interface After {
        void call(Object obj, Object obj2, List<Object> list);
    }

    public interface Before {
        void call(Chain chain);
    }

    public interface Chain {
        List<Object> args();

        void back();

        XposedInterface.Chain raw();

        void setArg(int i, Object obj);

        void setResult(Object obj);

        void skip();

        void skipWith(Object obj);

        Object thisObject();
    }

    private HookKit() {
    }

    public static void init(XposedModule xposedModule) {
        module = xposedModule;
    }

    public static ApplicationInfo moduleAppInfo() {
        try {
            XposedModule xposedModule = module;
            if (xposedModule != null) {
                return xposedModule.getModuleApplicationInfo();
            }
            return null;
        } catch (Throwable th) {
            log("moduleAppInfo 失败 " + th);
            return null;
        }
    }

    private static boolean ready() {
        return module != null;
    }

    public static void log(String str) {
        log(0, str);
    }

    public static void log(String str, String str2) {
        log(0, str, str2);
    }

    public static void log(String str, Throwable th) {
        log(0, str, th);
    }

    public static void log(String str, String str2, Throwable th) {
        log(0, str, str2, th);
    }

    public static void log(int i, String str) {
        if (!ready() || !LogMode.enabled(i)) {
            return;
        }
        module.log(4, Config.TAG, str);
    }

    public static void log(int i, String str, String str2) {
        if (!ready() || !LogMode.enabled(i)) {
            return;
        }
        module.log(4, str, str2);
    }

    public static void log(int i, String str, Throwable th) {
        if (!ready() || !LogMode.enabled(i)) {
            return;
        }
        module.log(6, Config.TAG, str, th);
    }

    public static void log(int i, String str, String str2, Throwable th) {
        if (!ready() || !LogMode.enabled(i)) {
            return;
        }
        module.log(6, str, str2, th);
    }

    public static Class<?> loadClass(ClassLoader classLoader, String str) {
        ConcurrentHashMap<String, Class<?>> concurrentHashMap;
        Class<?> cls;
        Class<?> cls2;
        if (str == null || (cls = (concurrentHashMap = CLASS_CACHE).get(str)) == (cls2 = NULL_MARKER)) {
            return null;
        }
        if (cls != null) {
            return cls;
        }
        Class<?> clsDoLoadClass = doLoadClass(classLoader, str);
        if (clsDoLoadClass != null) {
            cls2 = clsDoLoadClass;
        }
        concurrentHashMap.putIfAbsent(str, cls2);
        return clsDoLoadClass;
    }

    private static Class<?> doLoadClass(ClassLoader classLoader, String str) {
        if (classLoader != null) {
            try {
                return Class.forName(str, false, classLoader);
            } catch (Throwable th) {
            }
        }
        try {
            return Class.forName(str, false, ClassLoader.getSystemClassLoader());
        } catch (Throwable th2) {
            try {
                ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
                if (contextClassLoader != null && contextClassLoader != classLoader) {
                    return Class.forName(str, false, contextClassLoader);
                }
                return null;
            } catch (Throwable th3) {
                return null;
            }
        }
    }

    
    static final class Ctx implements Chain {
        final XposedInterface.Chain base;
        boolean hasResult;
        Object[] newArgs;
        Object result;
        boolean skipped;

        Ctx(XposedInterface.Chain chain) {
            this.base = chain;
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public XposedInterface.Chain raw() {
            return this.base;
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public Object thisObject() {
            return this.base.getThisObject();
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public List<Object> args() {
            return this.base.getArgs();
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public void skip() {
            this.skipped = true;
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public void skipWith(Object obj) {
            this.skipped = true;
            this.result = obj;
            this.hasResult = true;
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public void setResult(Object obj) {
            this.skipped = true;
            this.result = obj;
            this.hasResult = true;
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public void setArg(int i, Object obj) {
            if (this.newArgs == null) {
                List args = this.base.getArgs();
                this.newArgs = args == null ? new Object[0] : args.toArray(new Object[0]);
            }
            if (i >= 0) {
                Object[] objArr = this.newArgs;
                if (i < objArr.length) {
                    objArr[i] = obj;
                }
            }
        }

        @Override // com.hgdj.mod.HookKit.Chain
        public void back() {
        }
    }

    private static Object defaultValue(Class<?> cls) {
        if (cls == null || cls == Void.TYPE) {
            return null;
        }
        if (cls == Boolean.TYPE) {
            return Boolean.FALSE;
        }
        if (cls == Integer.TYPE) {
            return 0;
        }
        if (cls == Long.TYPE) {
            return 0L;
        }
        if (cls == Short.TYPE) {
            return (short) 0;
        }
        if (cls == Byte.TYPE) {
            return (byte) 0;
        }
        if (cls == Character.TYPE) {
            return (char) 0;
        }
        if (cls == Float.TYPE) {
            return Float.valueOf(0.0f);
        }
        if (cls == Double.TYPE) {
            return Double.valueOf(0.0d);
        }
        return null;
    }

    public static void hookBefore(Class<?> cls, String str, Before before) {
        hookBefore(cls, str, before, false);
    }

    public static void hookBefore(Class<?> cls, String str, final Before before, final boolean z) {
        Method methodFindMethod = findMethod(cls, str);
        if (methodFindMethod == null || !ready()) {
            return;
        }
        final Class<?> returnType = methodFindMethod.getReturnType();
        methodFindMethod.setAccessible(true);
        try {
            module.hook(methodFindMethod).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda0
                public final Object intercept(XposedInterface.Chain chain) {
                    return HookKit.lambda$hookBefore$0(before, z, returnType, chain);
                }
            });
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ Object lambda$hookBefore$0(Before before, boolean z, Class cls, XposedInterface.Chain chain) throws Throwable {
        Ctx ctx = new Ctx(chain);
        try {
            before.call(ctx);
        } catch (Throwable th) {
            log("hookBefore 回调异常（已吞掉，不影响宿主）: " + th);
        }
        if (!ctx.skipped) {
            return ctx.newArgs != null ? chain.proceed(ctx.newArgs) : chain.proceed();
        }
        if (ctx.hasResult) {
            return ctx.result;
        }
        if (z) {
            return defaultValue(cls);
        }
        return null;
    }

    public static boolean hookBeforeExact(Class<?> cls, String str, Class<?>[] clsArr, Before before) {
        return hookBeforeExactHandle(cls, str, clsArr, before) != null;
    }

    public static Object hookBeforeExactHandle(Class<?> cls, String str, Class<?>[] clsArr, final Before before) {
        if (cls == null || !ready()) {
            return null;
        }
        try {
            Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
            declaredMethod.setAccessible(true);
            final Class<?> returnType = declaredMethod.getReturnType();
            return module.hook(declaredMethod).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda4
                public final Object intercept(XposedInterface.Chain chain) {
                    return HookKit.lambda$hookBeforeExactHandle$1(before, returnType, chain);
                }
            });
        } catch (Throwable th) {
            log("hookBeforeExactHandle 失败 " + cls.getName() + "#" + str + " → " + th);
            return null;
        }
    }

    static /* synthetic */ Object lambda$hookBeforeExactHandle$1(Before before, Class cls, XposedInterface.Chain chain) throws Throwable {
        Ctx ctx = new Ctx(chain);
        try {
            before.call(ctx);
        } catch (Throwable th) {
            log("hookBeforeExactHandle 回调异常（已吞掉，不影响宿主）: " + th);
        }
        if (ctx.skipped) {
            return ctx.hasResult ? ctx.result : defaultValue(cls);
        }
        return ctx.newArgs != null ? chain.proceed(ctx.newArgs) : chain.proceed();
    }

    public static void unhook(Object obj) {
        try {
            if (obj instanceof XposedInterface.HookHandle) {
                ((XposedInterface.HookHandle) obj).unhook();
            }
        } catch (Throwable th) {
            log("unhook 失败（已吞掉，不影响宿主）: " + th);
        }
    }

    public static int hookAllByName(Class<?> cls, String str, Before before) {
        return hookAllByName(cls, str, before, false);
    }

    public static int hookAllByName(Class<?> cls, String str, final Before before, final boolean z) {
        if (cls == null || !ready()) {
            return 0;
        }
        int i = 0;
        for (Method method : declaredMethods(cls)) {
            if (method.getName().equals(str)) {
                final Class<?> returnType = method.getReturnType();
                method.setAccessible(true);
                try {
                    module.hook(method).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda5
                        public final Object intercept(XposedInterface.Chain chain) {
                            return HookKit.lambda$hookAllByName$2(before, z, returnType, chain);
                        }
                    });
                    i++;
                } catch (Throwable th) {
                    log("hookAllByName 失败 " + cls.getName() + "#" + str + " → " + th);
                }
            }
        }
        return i;
    }

    static /* synthetic */ Object lambda$hookAllByName$2(Before before, boolean z, Class cls, XposedInterface.Chain chain) throws Throwable {
        Ctx ctx = new Ctx(chain);
        try {
            before.call(ctx);
        } catch (Throwable th) {
            log("hookAllByName 回调异常（已吞掉，不影响宿主）: " + th);
        }
        if (!ctx.skipped) {
            return ctx.newArgs != null ? chain.proceed(ctx.newArgs) : chain.proceed();
        }
        if (ctx.hasResult) {
            return ctx.result;
        }
        if (z) {
            return defaultValue(cls);
        }
        return null;
    }

    public static void hookAfter(Class<?> cls, String str, final After after) {
        Method methodFindMethod = findMethod(cls, str);
        if (methodFindMethod == null || !ready()) {
            return;
        }
        methodFindMethod.setAccessible(true);
        try {
            module.hook(methodFindMethod).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda2
                public final Object intercept(XposedInterface.Chain chain) {
                    return HookKit.lambda$hookAfter$3(after, chain);
                }
            });
        } catch (Throwable th) {
        }
    }

    static /* synthetic */ Object lambda$hookAfter$3(After after, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            after.call(chain.getThisObject(), objProceed, chain.getArgs());
        } catch (Throwable th) {
        }
        return objProceed;
    }

    public static int hookAllAfterByName(Class<?> cls, String str, final After after) {
        if (cls == null || !ready()) {
            return 0;
        }
        int i = 0;
        for (Method method : declaredMethods(cls)) {
            if (method.getName().equals(str)) {
                method.setAccessible(true);
                try {
                    module.hook(method).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda3
                        public final Object intercept(XposedInterface.Chain chain) {
                            return HookKit.lambda$hookAllAfterByName$4(after, chain);
                        }
                    });
                    i++;
                } catch (Throwable th) {
                    log("hookAllAfterByName 失败 " + cls.getName() + "#" + str + " → " + th);
                }
            }
        }
        return i;
    }

    static /* synthetic */ Object lambda$hookAllAfterByName$4(After after, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            after.call(chain.getThisObject(), objProceed, chain.getArgs());
        } catch (Throwable th) {
        }
        return objProceed;
    }

    public static int hookAllConstructors(Class<?> cls, final After after) {
        if (cls == null || !ready()) {
            return 0;
        }
        int i = 0;
        for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            try {
                module.hook(constructor).intercept(new XposedInterface.Hooker() { // from class: com.hgdj.mod.HookKit$$ExternalSyntheticLambda1
                    public final Object intercept(XposedInterface.Chain chain) {
                        return HookKit.lambda$hookAllConstructors$5(after, chain);
                    }
                });
                i++;
            } catch (Throwable th) {
                log("hookAllConstructors 失败 " + cls.getName() + " → " + th);
            }
        }
        return i;
    }

    static /* synthetic */ Object lambda$hookAllConstructors$5(After after, XposedInterface.Chain chain) throws Throwable {
        Object objProceed = chain.proceed();
        try {
            after.call(chain.getThisObject(), objProceed, chain.getArgs());
        } catch (Throwable th) {
        }
        return objProceed;
    }

    private static Method findMethod(Class<?> cls, String str) {
        if (cls == null) {
            return null;
        }
        try {
            for (Method method : declaredMethods(cls)) {
                if (method.getName().equals(str)) {
                    return method;
                }
            }
            if (cls.getSuperclass() != null) {
                return findMethod(cls.getSuperclass(), str);
            }
        } catch (Throwable th) {
        }
        return null;
    }

    static Method[] declaredMethods(Class<?> cls) {
        Method[] declaredMethods;
        if (cls == null) {
            return EMPTY_METHODS;
        }
        Method[] methodArr = METHOD_CACHE.get(cls);
        if (methodArr != null) {
            return methodArr;
        }
        try {
            declaredMethods = cls.getDeclaredMethods();
        } catch (Throwable th) {
            declaredMethods = EMPTY_METHODS;
        }
        if (declaredMethods == null) {
            declaredMethods = EMPTY_METHODS;
        }
        METHOD_CACHE.put(cls, declaredMethods);
        return declaredMethods;
    }
}
