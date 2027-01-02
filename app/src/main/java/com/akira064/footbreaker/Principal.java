package com.akira064.footbreaker;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Una sola pantalla: el juego a pantalla completa, sin internet. */
public class Principal extends Activity {
    // Dirección interna que Android reserva para esto: no sale a la red y guarda las partidas
    private static final String CASA = "appassets.androidplatform.net";
    private static final String ATRAS =
        "(function(){try{var e=juego.estado,d=function(i){return document.getElementById(i)};"
        + "if(e==='menu'){if(!d('mIni').hidden)return 'salir';"
        + "d(d('mModo').hidden?'mOpc':'mModo').querySelector('[data-m=mIni]').click();return ''}"
        + "if(e==='fin'){juego.ir(d('fLig').hidden?'rap':'mapa');return ''}"
        + "if(e==='cromos'){juego.ir('mapa');return ''}"
        + "if(e==='play'){document.getElementById('bPausa').click();return ''}"
        + "if(e==='pausa'){document.getElementById('bSeguir').click();return ''}"
        + "var b=[].slice.call(document.querySelectorAll('button[aria-label^=\"Volver\"]'))"
        + ".filter(function(x){return x.getClientRects().length})[0];"
        + "if(b)b.click();else juego.ir('menu');return ''}catch(_){return 'salir'}})()";
    private WebView web;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        abre();
    }

    private void abre() {
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(12, 28, 44));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setHapticFeedbackEnabled(false);
        web.setOnLongClickListener(v -> true);
        WebSettings a = web.getSettings();
        a.setJavaScriptEnabled(true);
        a.setDomStorageEnabled(true);
        a.setMediaPlaybackRequiresUserGesture(false);
        a.setTextZoom(100);
        a.setSupportZoom(false);
        a.setAllowFileAccess(false);
        a.setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                String ruta = r.getUrl().getPath();
                if (CASA.equals(r.getUrl().getHost()) && ruta != null && ruta.length() > 1) {
                    try {
                        String tipo = ruta.endsWith(".woff2") ? "font/woff2" : ruta.endsWith(".webp") ? "image/webp"
                            : ruta.endsWith(".json") ? "application/json" : ruta.endsWith(".css") ? "text/css" : "text/html";
                        return new WebResourceResponse(tipo, tipo.startsWith("text") ? "utf-8" : null, getAssets().open(ruta.substring(1)));
                    } catch (IOException e) {
                        // no está en la app: responde vacío
                    }
                }
                return new WebResourceResponse("text/plain", "utf-8", 404, "No", null, new ByteArrayInputStream(new byte[0]));
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true;
            }

            @Override
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                if (v == web) {
                    ((ViewGroup) v.getParent()).removeView(v);
                    v.destroy();
                    abre();
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl("https://" + CASA + "/index.html");
        pantallaCompleta();
    }

    @SuppressWarnings("deprecation")
    private void pantallaCompleta() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    public void onWindowFocusChanged(boolean foco) {
        super.onWindowFocusChanged(foco);
        if (foco) pantallaCompleta();
    }

    @Override
    protected void onPause() {
        web.onPause(); // el juego se entera, se pone en pausa y calla la música
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        web.evaluateJavascript(ATRAS, r -> {
            if (r != null && r.contains("salir")) moveTaskToBack(true);
        });
    }
}
