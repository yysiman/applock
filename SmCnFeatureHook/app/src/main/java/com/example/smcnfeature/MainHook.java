package com.example.smcnfeature;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final String FEATURE_KEY = "SEC_FLOATING_FEATURE_SMARTMANAGER_CONFIG_PACKAGE_NAME";
    private static final String FEATURE_VALUE = "com.samsung.android.sm_cn";

    private static final Set<Class<?>> sHookedClasses =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private static final XC_MethodHook GET_STRING_HOOK = new XC_MethodHook() {
        @Override
        protected void beforeHookedMethod(MethodHookParam param) {
            if (param.args != null && param.args.length > 0 && FEATURE_KEY.equals(param.args[0])) {
                param.setResult(FEATURE_VALUE);
            }
        }
    };

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        hookFloatingFeature("com.samsung.android.feature.SemFloatingFeature", lpparam.classLoader, lpparam.packageName);
        hookFloatingFeature("com.samsung.android.feature.FloatingFeature", lpparam.classLoader, lpparam.packageName);
    }

    private void hookFloatingFeature(String className, ClassLoader classLoader, String pkgName) {
        Class<?> clazz = XposedHelpers.findClassIfExists(className, classLoader);
        if (clazz != null && sHookedClasses.add(clazz)) {
            XposedBridge.hookAllMethods(clazz, "getString", GET_STRING_HOOK);
            XposedBridge.log("[SmCnFeature] Hooked " + className + " in " + pkgName);
        }
    }
}
