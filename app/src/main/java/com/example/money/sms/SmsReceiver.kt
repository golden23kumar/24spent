package com.example.money.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.money.work.UpiRefreshScheduler

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        // We re-scan inbox to get stable SMS _id for Room primary key.
        UpiRefreshScheduler.enqueueImmediate(context)
    }
}

