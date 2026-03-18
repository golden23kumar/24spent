package com.example.money.sms

import java.util.Locale

object UpiSmsParser {
    private val allowedSenders = setOf(
        "HDFCBK",
        "SBIINB",
        "SBIUPI",
        "SBI",
        "ICICIB",
        "AXISBK",
        "PAYTM",
        "PYTMBK",
        "PYTMBANK",
        "YESBNK",
        "KOTAKB",
        "IDFCRD",
        "INDUSB",
        "CANBNK",
        "BOBTXN",
        "PNBSMS",
        "UNIONB",
        "CBSSBI",
        "SBIPSG",
        "SBICRD",
    )

    private val denyIfContains = listOf(
        "credited",
        "received",
        "refund",
        "cashback",
        "reversed",
        "reversal",
        "chargeback",
    )

    private val amountRegexes = listOf(
        // debited by Rs.123.45 / debited by 123.45
        Regex("""\bdebited\s+by\s+(?:rs\.?|inr)?\s*([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        // debited Rs.123.45 / debited 123.45
        Regex("""\bdebited\s+(?:rs\.?|inr)?\s*([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        // Rs.123.45 debited / INR123.45 debited
        Regex("""\b(?:rs\.?|inr)\s*([0-9,]+(?:\.[0-9]{1,2})?)\s*debited\b""", RegexOption.IGNORE_CASE),
        // INR123.45 spent
        Regex("""\b(?:inr)\s*([0-9,]+(?:\.[0-9]{1,2})?)\s*spent\b""", RegexOption.IGNORE_CASE),
        // Paid Rs.123.45 / Paid INR123.45
        Regex("""\bpaid\s+(?:rs\.?|inr)?\s*([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
    )

    data class Parsed(
        val amount: Double,
        val bank: String,
    )

    fun isAllowedSender(address: String?): Boolean {
        val a = address?.trim().orEmpty()
        if (a.isEmpty()) return false
        val upper = a.uppercase(Locale.ROOT)
        return allowedSenders.any { upper.contains(it) }
    }

    fun parse(address: String?, body: String?): Parsed? {
        if (!isAllowedSender(address)) return null
        val text = body?.trim().orEmpty()
        if (text.isEmpty()) return null

        val lower = text.lowercase(Locale.ROOT)
        if (!lower.contains("upi")) return null
        if (denyIfContains.any { lower.contains(it) }) return null

        val match = amountRegexes.firstNotNullOfOrNull { it.find(text) } ?: return null
        val amountStr = match.groupValues.getOrNull(1)?.replace(",", "")?.trim().orEmpty()
        val amount = amountStr.toDoubleOrNull() ?: return null
        if (amount <= 0.0) return null

        val bank = normalizeBank(address)
        return Parsed(amount = amount, bank = bank)
    }

    private fun normalizeBank(address: String?): String {
        val a = address?.trim().orEmpty()
        if (a.isEmpty()) return "Unknown"
        val upper = a.uppercase(Locale.ROOT)
        return allowedSenders.firstOrNull { upper.contains(it) } ?: upper
    }
}

