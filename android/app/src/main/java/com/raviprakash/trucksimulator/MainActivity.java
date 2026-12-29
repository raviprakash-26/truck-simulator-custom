package com.raviprakash.trucksimulator;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    private static final String GAME_URL = "https://truck-simulator-custom.vercel.app/";
    private WebView webView;

    private static final String TOUCH_CONTROLS = """
        (function(){
          if (document.getElementById('ts-mobile-ui')) return;
          const style = document.createElement('style');
          style.textContent = `
            #ts-mobile-ui{position:fixed;inset:0;z-index:2147483646;pointer-events:none;font-family:system-ui,sans-serif;color:white}
            #ts-mobile-ui .ts-toggle{pointer-events:auto;position:fixed;right:12px;top:12px;border:1px solid #ffffff66;border-radius:12px;background:#101820dd;color:#fff;padding:10px 13px;font-weight:800;font-size:12px;letter-spacing:.08em}
            #ts-mobile-ui .ts-pad{display:none;position:fixed;inset:0;pointer-events:none}
            #ts-mobile-ui.open .ts-pad{display:block}
            #ts-mobile-ui .ts-group{position:absolute;bottom:max(14px,env(safe-area-inset-bottom));display:flex;align-items:end;gap:9px;pointer-events:none}
            #ts-mobile-ui .ts-left{left:14px}
            #ts-mobile-ui .ts-right{right:14px;flex-wrap:wrap;justify-content:flex-end;max-width:48vw}
            #ts-mobile-ui button.ts-key{pointer-events:auto;touch-action:none;user-select:none;-webkit-user-select:none;border:1px solid #ffffff66;border-radius:18px;background:#101820cc;color:#fff;min-width:58px;height:58px;padding:0 13px;font-size:14px;font-weight:900;box-shadow:0 3px 10px #0007;backdrop-filter:blur(5px)}
            #ts-mobile-ui button.ts-key.ts-main{min-width:76px;height:76px;background:#d49a25ee;color:#111820;font-size:16px}
            #ts-mobile-ui button.ts-key.ts-small{min-width:48px;height:46px;border-radius:14px;font-size:12px}
            #ts-mobile-ui button.ts-key:active,#ts-mobile-ui button.ts-key.down{background:#f4c052;color:#101820;transform:scale(.96)}
            @media(max-height:420px){#ts-mobile-ui button.ts-key{min-width:50px;height:50px}#ts-mobile-ui button.ts-key.ts-main{min-width:66px;height:66px}}
          `;
          document.head.appendChild(style);
          const root = document.createElement('div');
          root.id = 'ts-mobile-ui';
          root.innerHTML =
            '<button class="ts-toggle" type="button">TOUCH CONTROLS</button>' +
            '<div class="ts-pad">' +
            '<div class="ts-group ts-left"><button class="ts-key" data-key="a">◀ LEFT</button><button class="ts-key" data-key="d">RIGHT ▶</button></div>' +
            '<div class="ts-group ts-right"><button class="ts-key ts-main" data-key="w">GAS</button><button class="ts-key" data-key="s">BRAKE</button><button class="ts-key ts-small" data-key="z">GEAR −</button><button class="ts-key ts-small" data-key="x">GEAR +</button><button class="ts-key ts-small" data-key="j">JAKE</button><button class="ts-key ts-small" data-key="c">CAM</button></div>' +
            '</div>';
          document.body.appendChild(root);
          root.querySelector('.ts-toggle').addEventListener('click', () => root.classList.toggle('open'));
          const codes = {a:'KeyA',d:'KeyD',w:'KeyW',s:'KeyS',z:'KeyZ',x:'KeyX',j:'KeyJ',c:'KeyC'};
          const fire = (type, key) => {
            const n = key.toUpperCase().charCodeAt(0);
            document.dispatchEvent(new KeyboardEvent(type, {
              key:key, code:codes[key], keyCode:n, which:n, bubbles:true, cancelable:true
            }));
          };
          root.querySelectorAll('[data-key]').forEach(button => {
            const key = button.dataset.key;
            let held = false;
            const down = event => {
              event.preventDefault();
              if (held) return;
              held = true;
              button.classList.add('down');
              fire('keydown', key);
            };
            const up = () => {
              if (!held) return;
              held = false;
              button.classList.remove('down');
              fire('keyup', key);
            };
            button.addEventListener('pointerdown', down);
            button.addEventListener('pointerup', up);
            button.addEventListener('pointercancel', up);
            button.addEventListener('pointerleave', up);
            button.addEventListener('contextmenu', event => event.preventDefault());
          });
        })();
        """;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        applyImmersiveMode();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(8, 13, 18));
        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(8, 13, 18));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setUserAgentString(settings.getUserAgentString() + " TruckSimulatorAndroid/1.0");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                view.evaluateJavascript(TOUCH_CONTROLS, null);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) showOfflineMessage();
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                android.util.Log.d("TruckSimulator", message.message() + " (" +
                        message.sourceId() + ":" + message.lineNumber() + ")");
                return true;
            }
        });

        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        webView.loadUrl(GAME_URL);
    }

    private void showOfflineMessage() {
        String html = "<!doctype html><meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<body style='margin:0;background:#101820;color:#eef2f5;font:16px system-ui;display:grid;place-items:center;height:100vh;text-align:center'>" +
                "<main><h2>Truck Simulator</h2><p>Internet connection is required to load the game.</p>" +
                "<button onclick='location.reload()' style='padding:14px 22px;border:0;border-radius:10px;background:#ffbf31;font-weight:800'>RETRY</button></main></body>";
        webView.loadDataWithBaseURL(GAME_URL, html, "text/html", "UTF-8", null);
    }

    private void applyImmersiveMode() {
        Window window = getWindow();
        window.setStatusBarColor(Color.BLACK);
        window.setNavigationBarColor(Color.BLACK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            window.getInsetsController().hide(
                    android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
            window.getInsetsController().setSystemBarsBehavior(
                    android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) applyImmersiveMode();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript(
                "document.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',code:'Escape',keyCode:27,which:27,bubbles:true}));" +
                "document.dispatchEvent(new KeyboardEvent('keyup',{key:'Escape',code:'Escape',keyCode:27,which:27,bubbles:true}));",
                null);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
