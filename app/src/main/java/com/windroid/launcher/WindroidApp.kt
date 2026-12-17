package com.windroid.launcher

import android.app.Application
import com.topjohnwu.superuser.Shell
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WindroidApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // libsu global shell ayari: Magisk ve KernelSU ile uyumlu
        Shell.setDefaultBuilder(
            Shell.Builder.create()
                .setFlags(Shell.FLAG_REDIRECT_STDERR)
                .setTimeout(10)
        )
    }
}
