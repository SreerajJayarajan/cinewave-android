package com.cinewave.tvphone

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(8, 8, 8))
            isFocusable = true
            isFocusableInTouchMode = true
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                blockNetworkImage = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                javaScriptCanOpenWindowsAutomatically = true
                setSupportMultipleWindows(false)
                builtInZoomControls = false
                displayZoomControls = false
                userAgentString = userAgentString.replace("; wv", "")
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view == null) return
                    customViewCallback?.onCustomViewHidden()
                    customView = view
                    customViewCallback = callback
                    (window.decorView as FrameLayout).addView(view, FrameLayout.LayoutParams(-1, -1))
                    window.decorView.systemUiVisibility = immersiveFlags()
                }
                override fun onHideCustomView() { hideCustomView() }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "https" && (uri.host == "ggtrdchyg.work.gd")) return false
                    if (uri.scheme == "http" || uri.scheme == "https") {
                        return try { startActivity(Intent(Intent.ACTION_VIEW, uri)); true }
                        catch (_: ActivityNotFoundException) { false }
                    }
                    if (uri.scheme == "intent") {
                        return try { startActivity(Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)); true }
                        catch (_: Exception) { false }
                    }
                    return true
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    injectTvNavigationEnhancements()
                }
            }
        }
        setContentView(webView)
        if (savedInstanceState == null) webView.loadUrl(HOME)
        else webView.restoreState(savedInstanceState)
    }

    private fun injectTvNavigationEnhancements() {
        val script = """
            (function(){
              if(window.__cwTvReady) return; window.__cwTvReady=true;
              var style=document.createElement('style');
              style.textContent=':focus-visible{outline:3px solid #e50914!important;outline-offset:4px!important;transform:scale(1.035);z-index:99} video{max-width:100%;}';
              document.head && document.head.appendChild(style);
              var selector='a,button,input,select,textarea,[tabindex]:not([tabindex="-1"])';
              function items(){return Array.from(document.querySelectorAll(selector)).filter(function(e){var r=e.getBoundingClientRect(),s=getComputedStyle(e);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none'&&!e.disabled;});}
              document.addEventListener('keydown',function(e){
                if(![37,38,39,40].includes(e.keyCode)) return;
                var active=document.activeElement; if(active && (active.tagName==='VIDEO'||active.tagName==='INPUT'||active.tagName==='TEXTAREA'||active.isContentEditable)) return;
                var all=items(); if(!all.length)return;
                if(!active||!all.includes(active)){all[0].focus();e.preventDefault();return;}
                var a=active.getBoundingClientRect(), ax=a.left+a.width/2, ay=a.top+a.height/2, best=null, score=Infinity;
                all.forEach(function(el){if(el===active)return;var r=el.getBoundingClientRect(),x=r.left+r.width/2,y=r.top+r.height/2,dx=x-ax,dy=y-ay;
                  var primary=e.keyCode===37?-dx:e.keyCode===39?dx:e.keyCode===38?-dy:dy;
                  var cross=(e.keyCode===37||e.keyCode===39)?Math.abs(dy):Math.abs(dx);
                  if(primary>2){var v=primary+cross*2.2;if(v<score){score=v;best=el;}}
                });
                if(best){best.focus({preventScroll:true});best.scrollIntoView({block:'nearest',inline:'nearest',behavior:'smooth'});e.preventDefault();}
              },true);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun immersiveFlags(): Int = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        or View.SYSTEM_UI_FLAG_FULLSCREEN
        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

    private fun hideCustomView() {
        val view = customView ?: return
        (window.decorView as FrameLayout).removeView(view)
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        window.decorView.systemUiVisibility = immersiveFlags()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        if (customView != null) { hideCustomView(); return }
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && customView != null) { hideCustomView(); return true }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        if (::webView.isInitialized) { webView.stopLoading(); webView.destroy() }
        super.onDestroy()
    }

    companion object { private const val HOME = "https://ggtrdchyg.work.gd/" }
}
