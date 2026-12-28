package com.diehao.noads;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Shared injection logic for legacy Xposed and libxposed entries. */
public final class Injector {

    public static final String TARGET_PACKAGE = "com.ldjx.accountmanager";
    public static final String TAG = "DiehaoNoAds";

    public static final String JS =
            "(function(){"
            + "var hn=location.hostname;"
            + "if(hn!==''&&hn!=='tauri.localhost'&&hn!=='hotdist.localhost'"
            + "&&hn!=='ipc.localhost'&&hn!=='localhost')return;"
            + "try{localStorage.setItem('maam_sponsor_banner_hidden_v1','1');}catch(e){}"
            + "var css='[class*=\"sponsor\"],[class*=\"Sponsor\"],[id*=\"sponsor\"],.sp-zone-dots{display:none!important}'+'.me-section:has(>#mobile-sponsors-btn){display:none!important}'"
            + "+'label:has(#appearance-sponsor-banner-enabled){display:none!important}';"
            + "if(!document.getElementById('diehao-noads-style')){"
            + "var s=document.createElement('style');s.id='diehao-noads-style';s.textContent=css;"
            + "(document.head||document.documentElement).appendChild(s);}"
            + "function clean(){"
            + "var els=document.querySelectorAll('[class*=\"sponsor\"],[class*=\"Sponsor\"],[id*=\"sponsor\"],.sp-zone-dots,.me-section:has(>#mobile-sponsors-btn)');"
            + "for(var i=0;i<els.length;i++){els[i].remove();}"
            + "var heads=document.querySelectorAll('.me-section-title');"
            + "for(var j=0;j<heads.length;j++){var tx=(heads[j].textContent||'').trim();"
            + "if(tx==='赞助商'||tx==='Sponsors'||tx==='Sponsor'){heads[j].remove();}}"
            + "}"
            + "clean();"
            + "if(!window.__diehaoNoAdsObserver&&document.documentElement){"
            + "window.__diehaoNoAdsObserver=1;"
            + "new MutationObserver(clean).observe(document.documentElement,{childList:true,subtree:true});}"
            + "function patchInvoke(holder){"
            + "if(!holder||typeof holder.invoke!=='function'||holder.__diehaoNoAdsPatched)return;"
            + "var orig=holder.invoke.bind(holder);holder.__diehaoNoAdsPatched=1;"
            + "holder.invoke=function(cmd,args,opts){"
            + "if(cmd==='get_sponsors'){return Promise.resolve({enabled:false,visibility:'off',"
            + "previewMode:false,bannerDismissible:false,sidebarLayout:'carousel',"
            + "carouselIntervalSec:6,entryText:'',entryBadge:'',title:'',subtitle:'',"
            + "items:[],version:0,updatedAtMs:0});}"
            + "return orig(cmd,args,opts);};}"
            + "patchInvoke(window.__TAURI_INTERNALS__);"
            + "if(window.__TAURI__&&window.__TAURI__.core)patchInvoke(window.__TAURI__.core);"
            + "if(!window.__diehaoNoAdsTimer){window.__diehaoNoAdsTimer=1;"
            + "setInterval(function(){clean();patchInvoke(window.__TAURI_INTERNALS__);"
            + "if(window.__TAURI__&&window.__TAURI__.core)patchInvoke(window.__TAURI__.core);},700);}"
            + "})();";

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private Injector() {
    }

    public static void toastLoaded(final Application app) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(app, "叠号去广告模块已加载", Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        }, 1500L);
    }

    public static void scheduleInjectFromRoot(final View root) {
        long[] delays = {300L, 1200L, 3000L};
        for (long delay : delays) {
            HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    List<WebView> webViews = new ArrayList<>();
                    collectWebViews(root, webViews);
                    for (WebView webView : webViews) {
                        injectIfMainUi(webView);
                    }
                }
            }, delay);
        }
    }

    public static void scheduleInject(final WebView webView) {
        long[] delays = {300L, 1000L, 2500L, 5000L};
        for (long delay : delays) {
            HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    injectIfMainUi(webView);
                }
            }, delay);
        }
    }

    public static void injectIfMainUi(WebView webView) {
        try {
            String url = webView.getUrl();
            if (!isMainUiUrl(url)) {
                return;
            }
            Log.i(TAG, "inject into " + url);
            webView.evaluateJavascript(JS, null);
        } catch (Throwable t) {
            Log.w(TAG, "inject failed", t);
        }
    }

    public static boolean isMainUiUrl(String url) {
        if (url == null || url.isEmpty() || "about:blank".equals(url)) {
            return true;
        }
        return url.contains("tauri.localhost")
                || url.contains("hotdist.localhost")
                || url.contains("ipc.localhost")
                || url.startsWith("http://localhost")
                || url.startsWith("https://localhost");
    }

    private static void collectWebViews(View view, List<WebView> out) {
        if (view instanceof WebView) {
            out.add((WebView) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectWebViews(group.getChildAt(i), out);
            }
        }
    }
}
