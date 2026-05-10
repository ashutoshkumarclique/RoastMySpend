package com.example.roastmyspend.parser

import android.util.Log
import com.example.roastmyspend.model.Transaction

object TransactionParser {
    private val merchantCategories = mapOf(
        "swiggy" to "Food Delivery",
        "zomato" to "Food Delivery",
        "blinkit" to "Food Delivery",
        "zepto" to "Food Delivery",
        "netflix" to "Subscription",
        "spotify" to "Subscription",
        "prime" to "Subscription",
        "hotstar" to "Subscription",
        "uber" to "Travel",
        "ola" to "Travel",
        "rapido" to "Travel",
        "amazon" to "Shopping",
        "flipkart" to "Shopping",
        "myntra" to "Shopping"
    )

    private val transactionIndicators = listOf(
        "debited",
        "credited",
        "paid",
        "payment",
        "txn",
        "amount",
        "amt",
        "dr",
        "cr",
        "due",
        "paid to"
    )

    private val ignorePatterns = listOf(
        "ifsc",
        "account",
        "acct",
        "a/c",
        "balance",
        "available",
        "transaction id",
        "txn id",
        "reference",
        "ref no",
        "ref",
        "statement",
        "bank",
        "branch",
        "visa",
        "mastercard",
        "card no",
        "mobile",
        "phone",
        "upi ref",
        "upi id"
    )

    private val currencyPattern = Regex("(?:₹|Rs\\.?|INR)", RegexOption.IGNORE_CASE)
    private val amountHintPattern = Regex("(?:debited|credited|paid|payment|txn|amount|amt|dr|cr|due|paid to)", RegexOption.IGNORE_CASE)
    private val phonePattern = Regex("\\b(?:\\+?91[\\s-]?)?[6-9]\\d{9}\\b")
    private val datePattern = Regex("\\b\\d{1,2}[./-]\\d{1,2}[./-]\\d{2,4}\\b")
    private val timePattern = Regex("\\b\\d{1,2}:\\d{2}(?::\\d{2})?\\b")
    private val transactionIdPattern = Regex("\\b(?:txn id|transaction id|txnid|ref(?:erence)? no|upi ref|upi id)\\b", RegexOption.IGNORE_CASE)
    private val accountPattern = Regex("\\b(?:account|acct|a/c|acc)\\b", RegexOption.IGNORE_CASE)

    private val amountRegexes = listOf(
        Regex("(?:₹|Rs\\.?|INR)\\s*([\\d,]+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE),
        Regex("(?:txn amount|amount|amt|paid to|paid|dr|cr|debit(?:ed)?|credit(?:ed)?|payment|due)\\s*[:/\\-]?\\s*(?:₹|Rs\\.?|INR)?\\s*([\\d,]+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE),
        Regex("\\b([\\d,]+(?:\\.\\d{1,2})?)\\b")
    )

    fun parse(rawText: String): List<Transaction> {
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return lines.mapNotNullIndexed { index, line ->
            parseLine(line, index)
        }
    }

    private fun parseLine(line: String, index: Int): Transaction? {
        val normalizedLine = line.replace(Regex("\\s+"), " ")
        if (isIgnoredLine(normalizedLine)) {
            Log.d("RoastDebug", "Parser ignoring line: '$normalizedLine'")
            return null
        }

        val amount = extractAmount(normalizedLine)
        if (amount == null) {
            Log.d("RoastDebug", "Parser rejected line: '$normalizedLine' because amount was not accepted")
            return null
        }

        val merchant = detectMerchant(normalizedLine)
        val category = categorizeMerchant(merchant)
        val isLikely = isLikelyTransaction(normalizedLine, merchant)

        Log.d(
            "RoastDebug",
            "Parser raw line='$normalizedLine' amount='$amount' merchant='$merchant' category='$category' likely=$isLikely"
        )

        if (!isLikely) {
            Log.d("RoastDebug", "Parser rejected line: '$normalizedLine' because it was not likely a transaction")
            return null
        }

        return Transaction(
            id = "txn-${index + 1}",
            merchant = merchant,
            amount = amount,
            category = category,
            rawText = normalizedLine,
        )
    }

    private fun isIgnoredLine(line: String): Boolean {
        val lower = line.lowercase()
        if (ignorePatterns.any { lower.contains(it) }) {
            return true
        }

        if (phonePattern.containsMatchIn(line) && !containsAmountHint(line)) {
            return true
        }

        if (datePattern.containsMatchIn(line) && !containsAmountHint(line)) {
            return true
        }

        if (timePattern.containsMatchIn(line) && !containsAmountHint(line)) {
            return true
        }

        if (transactionIdPattern.containsMatchIn(line) && !containsAmountHint(line)) {
            return true
        }

        if (line.matches(Regex("^[\\d, .:-]+${'$'}")) && !containsAmountHint(line)) {
            return true
        }

        return false
    }

    private fun extractAmount(line: String): String? {
        if (!containsAmountHint(line)) {
            Log.d("RoastDebug", "Amount rejected because line has no amount hint: '$line'")
            return null
        }

        amountRegexes.forEach { regex ->
            regex.findAll(line).forEach { match ->
                val value = match.groupValues[1]
                val cleaned = value.replace(",", "")

                if (phonePattern.matches(cleaned)) {
                    Log.d("RoastDebug", "Amount rejected because value looks like a phone number: '$cleaned'")
                    return@forEach
                }

                if (isDateValue(cleaned)) {
                    Log.d("RoastDebug", "Amount rejected because value looks like a date: '$cleaned'")
                    return@forEach
                }

                if (isTimeValue(cleaned)) {
                    Log.d("RoastDebug", "Amount rejected because value looks like a time: '$cleaned'")
                    return@forEach
                }

                if (!cleaned.matches(Regex("^[0-9]+(?:\\.[0-9]{1,2})?${'$'}"))) {
                    Log.d("RoastDebug", "Amount rejected because value is not numeric: '$cleaned'")
                    return@forEach
                }

                if (!isAmountInRange(cleaned)) {
                    Log.d("RoastDebug", "Amount rejected because value is outside allowed range: '$cleaned'")
                    return@forEach
                }

                if (!containsAmountSymbol(line) && !containsAmountKeyword(line)) {
                    Log.d("RoastDebug", "Amount rejected because line has no currency symbol or amount keyword: '$line'")
                    return@forEach
                }

                Log.d("RoastDebug", "Amount accepted: '$cleaned' from line '$line'")
                return cleaned
            }
        }

        return null
    }

    private fun containsAmountHint(line: String): Boolean {
        return containsAmountSymbol(line) || containsAmountKeyword(line)
    }

    private fun containsAmountSymbol(line: String): Boolean {
        return currencyPattern.containsMatchIn(line)
    }

    private fun containsAmountKeyword(line: String): Boolean {
        return amountHintPattern.containsMatchIn(line)
    }

    private fun isDateValue(value: String): Boolean {
        return datePattern.matches(value)
    }

    private fun isTimeValue(value: String): Boolean {
        return timePattern.matches(value)
    }

    private fun isAmountInRange(value: String): Boolean {
        val number = value.toDoubleOrNull() ?: return false
        return number >= 1.0 && number <= 100000.0
    }

    private fun detectMerchant(line: String): String {
        val lowerCaseLine = line.lowercase()
        merchantCategories.keys.forEach { merchant ->
            if (lowerCaseLine.contains(merchant)) {
                return merchant.replaceFirstChar { it.uppercase() }
            }
        }

        val paidTo = Regex("paid to\\s+([A-Za-z0-9 &._-]+)", RegexOption.IGNORE_CASE).find(line)
        if (paidTo != null) {
            return cleanMerchant(paidTo.groupValues[1])
        }

        val afterSlash = Regex("(?:/|\\\\|\\s)([A-Za-z0-9]{3,})${'$'}").find(line)
        if (afterSlash != null) {
            return cleanMerchant(afterSlash.groupValues[1])
        }

        val amountPattern = Regex("(?:₹|Rs\\.?|INR)?\\s*[\\d,]+(?:\\.\\d{1,2})?\\s*[\\-/]\\s*([A-Za-z0-9 &._-]+)", RegexOption.IGNORE_CASE)
        val amountMatch = amountPattern.find(line)
        if (amountMatch != null) {
            return cleanMerchant(amountMatch.groupValues[1])
        }

        return line.split(' ', '-', ',', '/', ':')
            .map { it.trim() }
            .firstOrNull { it.length >= 3 && it.any { char -> char.isLetterOrDigit() } }
            ?.let { cleanMerchant(it) }
            ?: "Unknown Merchant"
    }

    private fun cleanMerchant(raw: String): String {
        return raw.trim()
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .takeIf { it.isNotBlank() }
            ?.replaceFirstChar { it.uppercase() }
            ?: "Unknown Merchant"
    }

    private fun categorizeMerchant(merchant: String): String {
        val lower = merchant.lowercase()
        return merchantCategories.entries
            .firstOrNull { lower.contains(it.key) }
            ?.value
            ?: "Other"
    }

    private fun isLikelyTransaction(line: String, merchant: String): Boolean {
        val lower = line.lowercase()
        val hasIndicator = transactionIndicators.any { lower.contains(it) }
        val hasKnownMerchant = merchant != "Unknown Merchant"
        return hasIndicator || hasKnownMerchant
    }
}

private inline fun <T, R> Iterable<T>.mapNotNullIndexed(transform: (index: Int, T) -> R?): List<R> {
    val list = mutableListOf<R>()
    forEachIndexed { index, item ->
        val result = transform(index, item)
        if (result != null) list.add(result)
    }
    return list
}
