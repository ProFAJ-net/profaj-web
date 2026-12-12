package com.profaj.app

import android.content.Context

object Prefs {
    private const val FILE = "profaj"
    fun url(ctx: Context): String =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("url", null) ?: BuildConfig.DEFAULT_URL

    fun setUrl(ctx: Context, value: String) =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString("url", value).apply()

    fun lockEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean("lock", true)

    fun setLockEnabled(ctx: Context, on: Boolean) =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean("lock", on).apply()
}
