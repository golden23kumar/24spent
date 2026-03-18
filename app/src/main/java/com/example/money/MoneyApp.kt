package com.example.money

import android.app.Application
import com.example.money.work.UpiRefreshScheduler

class MoneyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        UpiRefreshScheduler.ensurePeriodicScheduled(this)
    }
}

