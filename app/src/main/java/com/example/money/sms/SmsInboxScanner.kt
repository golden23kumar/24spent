package com.example.money.sms

import android.content.Context
import android.net.Uri
import android.provider.Telephony
import com.example.money.data.Transaction
import com.example.money.data.TransactionRepository

class SmsInboxScanner(
    private val context: Context,
) {
    fun scanLast24h(nowMs: Long = System.currentTimeMillis()): List<Transaction> {
        val cutoffMs = nowMs - TransactionRepository.DAY_MS
        val resolver = context.contentResolver

        val uri: Uri = Telephony.Sms.Inbox.CONTENT_URI
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
        )
        val selection = "${Telephony.Sms.DATE} >= ?"
        val selectionArgs = arrayOf(cutoffMs.toString())
        val sortOrder = "${Telephony.Sms.DATE} DESC"

        val out = ArrayList<Transaction>(128)
        resolver.query(uri, projection, selection, selectionArgs, sortOrder)?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addrIdx = c.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIdx = c.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIdx = c.getColumnIndexOrThrow(Telephony.Sms.DATE)

            while (c.moveToNext()) {
                val smsId = c.getLong(idIdx)
                val address = c.getString(addrIdx)
                val body = c.getString(bodyIdx)
                val ts = c.getLong(dateIdx)

                val parsed = UpiSmsParser.parse(address, body) ?: continue
                out.add(
                    Transaction(
                        smsId = smsId,
                        amount = parsed.amount,
                        bank = parsed.bank,
                        timestamp = ts,
                    ),
                )
            }
        }
        return out
    }
}

