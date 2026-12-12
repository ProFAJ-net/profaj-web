package com.profaj.app

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient

/** Pergunta de idioma mostrada por cima do ecrã de bloqueio. */
class LockActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        web = WebView(this)
        web.setupProfaj()
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(Bridge(), "ProfajNative")
        setContentView(web)
        web.loadUrl(Prefs.url(this))
    }

    inner class Bridge {
        /** Chamado pela app web quando a pergunta foi respondida ou saltada. */
        @JavascriptInterface
        fun unlock() {
            runOnUiThread {
                val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
                if (Build.VERSION.SDK_INT >= 26 && km.isKeyguardLocked) {
                    km.requestDismissKeyguard(this@LockActivity, object : KeyguardManager.KeyguardDismissCallback() {
                        override fun onDismissSucceeded() = finishAndRemoveTask()
                        override fun onDismissCancelled() = finishAndRemoveTask()
                        override fun onDismissError() = finishAndRemoveTask()
                    })
                } else {
                    finishAndRemoveTask()
                }
            }
        }
    }

    // A pergunta só termina ao responder ou ao tocar em "Saltar".
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {}

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }
}
