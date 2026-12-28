package com.diehao.noads;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;

import java.util.List;
import java.util.Map;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

/** libxposed (modern LSPosed) entry, declared in META-INF/xposed/java_init.list. */
public class ModernEntry extends XposedModule {

    @Override
    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam param) {
        if (!Injector.TARGET_PACKAGE.equals(param.getPackageName())) {
            return;
        }
        Log.i(Injector.TAG, "modern hooking " + param.getPackageName());
        try {

            hook(WebView.class.getDeclaredMethod("loadUrl", String.class)).intercept(new Hooker() {
                @Override
                public Object intercept(Chain chain) throws Throwable {
                    Object result = chain.proceed();
                    List<Object> args = chain.getArgs();
                    if (!args.isEmpty() && Injector.isMainUiUrl((String) args.get(0))) {
                        Injector.scheduleInject((WebView) chain.getThisObject());
                    }
                    return result;
                }
            });

            hook(WebView.class.getDeclaredMethod("loadUrl", String.class, Map.class))
                    .intercept(new Hooker() {
                        @Override
                        public Object intercept(Chain chain) throws Throwable {
                            Object result = chain.proceed();
                            List<Object> args = chain.getArgs();
                            if (!args.isEmpty()
                                    && Injector.isMainUiUrl((String) args.get(0))) {
                                Injector.scheduleInject((WebView) chain.getThisObject());
                            }
                            return result;
                        }
                    });

            hook(WebView.class.getDeclaredMethod("loadDataWithBaseURL",
                    String.class, String.class, String.class, String.class, String.class))
                    .intercept(new Hooker() {
                        @Override
                        public Object intercept(Chain chain) throws Throwable {
                            Object result = chain.proceed();
                            Injector.scheduleInject((WebView) chain.getThisObject());
                            return result;
                        }
                    });

            hook(Activity.class.getDeclaredMethod("onResume")).intercept(new Hooker() {
                @Override
                public Object intercept(Chain chain) throws Throwable {
                    Object result = chain.proceed();
                    Activity activity = (Activity) chain.getThisObject();
                    View decor = activity.getWindow() != null
                            ? activity.getWindow().getDecorView() : null;
                    if (decor != null) {
                        Injector.scheduleInjectFromRoot(decor);
                    }
                    return result;
                }
            });
        } catch (Throwable t) {
            Log.w(Injector.TAG, "modern hook setup failed", t);
        }

        // Append our script to RustWebView initScripts (document-start).
        try {
            Class<?> rustWebView = Class.forName(
                    Injector.TARGET_PACKAGE + ".RustWebView", false,
                    param.getDefaultClassLoader());
            hook(rustWebView.getDeclaredConstructor(
                    Context.class, String[].class, String.class)).intercept(new Hooker() {
                @Override
                public Object intercept(Chain chain) throws Throwable {
                    List<Object> args = chain.getArgs();
                    String[] scripts = (String[]) args.get(1);
                    String[] merged = new String[(scripts == null ? 0 : scripts.length) + 1];
                    if (scripts != null) {
                        System.arraycopy(scripts, 0, merged, 0, scripts.length);
                    }
                    merged[merged.length - 1] = Injector.JS;
                    Object[] newArgs = args.toArray();
                    newArgs[1] = merged;
                    Log.i(Injector.TAG, "initScript appended");
                    return chain.proceed(newArgs);
                }
            });
        } catch (Throwable t) {
            Log.w(Injector.TAG, "RustWebView hook failed", t);
        }
    }
}
