package com.diehao.noads;

import android.app.Activity;
import android.app.Application;
import android.view.View;
import android.webkit.WebView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Legacy Xposed entry (assets/xposed_init). */
public class HookEntry implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!Injector.TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }
        XposedBridge.log(Injector.TAG + ": legacy hooking " + lpparam.packageName);

        XposedHelpers.findAndHookMethod(WebView.class, "loadUrl", String.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (Injector.isMainUiUrl((String) param.args[0])) {
                            Injector.scheduleInject((WebView) param.thisObject);
                        }
                    }
                });

        XposedHelpers.findAndHookMethod(WebView.class, "loadUrl", String.class,
                java.util.Map.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (Injector.isMainUiUrl((String) param.args[0])) {
                            Injector.scheduleInject((WebView) param.thisObject);
                        }
                    }
                });

        XposedHelpers.findAndHookMethod(WebView.class, "loadDataWithBaseURL",
                String.class, String.class, String.class, String.class, String.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Injector.scheduleInject((WebView) param.thisObject);
                    }
                });

        try {
            XposedHelpers.findAndHookConstructor(
                    Injector.TARGET_PACKAGE + ".RustWebView", lpparam.classLoader,
                    android.content.Context.class, String[].class, String.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            String[] scripts = (String[]) param.args[1];
                            String[] merged = new String[(scripts == null ? 0 : scripts.length) + 1];
                            if (scripts != null) {
                                System.arraycopy(scripts, 0, merged, 0, scripts.length);
                            }
                            merged[merged.length - 1] = Injector.JS;
                            param.args[1] = merged;
                        }
                    });
        } catch (Throwable t) {
            XposedBridge.log(Injector.TAG + ": RustWebView hook failed: " + t);
        }

        XposedHelpers.findAndHookMethod(Activity.class, "onResume",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        Activity activity = (Activity) param.thisObject;
                        View decor = activity.getWindow() != null
                                ? activity.getWindow().getDecorView() : null;
                        if (decor != null) {
                            Injector.scheduleInjectFromRoot(decor);
                        }
                    }
                });
    }
}
