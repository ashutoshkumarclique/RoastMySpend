package com.example.roastmyspend.parser

import android.util.Log
import com.example.roastmyspend.model.SmsMessage
import com.example.roastmyspend.model.Transaction
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

data class SmsParseResult(
    val scannedCount: Int,
    val senderFilteredCount: Int,
    val keywordFilteredCount: Int,
    val parsedCount: Int,
    val reviewCount: Int,
    val rejectedCount: Int,
    val acceptedTransactions: List<Transaction>,
    val reviewNeededTransactions: List<Transaction>,
    val cleanedTransactions: List<Transaction>
)

object SmsTransactionParser {
    private val sourcePatterns = listOf(
        "gpay",
        "google pay",
        "googlepay",
        "phonepe",
        "paytm",
        "amazonpay",
        "amazon pay",
        "mobikwik",
        "paypal",
        "icici",
        "hdfc",
        "sbi",
        "axis",
        "yes bank",
        "kotak",
        "bank",
        "upi"
    )

    private val paymentKeywords = listOf(
        "debited",
        "credited",
        "paid",
        "spent",
        "upi",
        "txn",
        "transaction",
        "payment",
        "transferred"
    )

    private val rejectKeywords = listOf(
        "otp",
        "coupon",
        "offer",
        "discount",
        "order delivered",
        "tracking",
        "sale",
        "promo",
        "voucher",
        "cashback",
        "invoice",
        "bill due",
        "due date"
    )

    private val restaurantKeywords = listOf(
        "pizza", "burger", "cafe", "coffee", "biryani", "kitchen", "bakery", "foods", "restaurant", "grill",
        "diner", "eatery", "food", "cuisine", "deli", "bistro", "pub", "bar", "lounge", "dhaba",
        "tiffin", "mess", "canteen", "juice", "shake", "snack", "fast food", "takeaway", "delivery",
        "dominos", "pizzahut", "kfc", "mcdonalds", "burger king", "subway", "starbucks", "ccd",
        "barista", "chai", "tea", "sandwich", "pasta", "noodles", "chinese", "italian", "continental"
    )

    private val groceryKeywords = listOf(
        "mart", "grocery", "fresh", "supermarket", "store", "market", "shop", "retail",
        "departmental", "provision", "kirana", "general store", "convenience", "hypermarket",
        "bigbasket", "grofers", "blinkit", "zepto", "swiggy instamart", "dmart", "reliance fresh",
        "more", "spencers", "nilgiris", "food bazaar", "vegetable", "fruit", "dairy", "milk",
        "bread", "bakery", "meat", "fish", "chicken", "eggs", "rice", "wheat", "pulses", "spices"
    )

    private val travelKeywords = listOf(
        "travels", "taxi", "cab", "metro", "bus", "train", "flight", "airline", "booking",
        "tour", "travel", "ride", "auto", "rickshaw", "ola", "uber", "rapido", "makemytrip",
        "redbus", "irctc", "railway", "airport", "station", "terminal", "ola cabs", "uber cab",
        "bus ticket", "flight ticket", "hotel", "booking.com", "expedia", "goibibo", "yatra", "cleartrip"
    )

    private val shoppingKeywords = listOf(
        "amazon", "flipkart", "myntra", "ajio", "snapdeal", "ebay", "shopping", "mall",
        "boutique", "fashion", "clothing", "apparel", "shoes", "accessories", "jewelry",
        "electronics", "mobile", "laptop", "gadget", "home", "furniture", "decoration",
        "pharmacy", "drugstore", "health", "beauty", "cosmetics", "jewellery", "gifts", "stationery"
    )

    private val subscriptionKeywords = listOf(
        "netflix", "spotify", "prime", "hotstar", "zee5", "altbalaji", "disney", "hulu",
        "subscription", "monthly", "annual", "plan", "membership", "premium", "vip",
        "saas", "netflix india", "spotify premium", "amazon prime", "prime video", "hotstar premium", "apple music", "youtube premium"
    )

    private val utilityKeywords = listOf(
        "electricity", "power", "water", "gas", "telephone", "mobile", "internet", "broadband",
        "utility", "bill", "recharge", "dth", "postpaid", "prepaid", "mobile recharge", "data pack",
        "wifi", "cable", "jio", "airtel", "vi", "bsnl", "reliance", "tata sky", "dish tv",
        "insurance", "policy", "premium", "payment"
    )

    private val healthcareKeywords = listOf(
        "pharmacy", "medicare", "medplus", "apollo", "fortis", "max healthcare", "clinic",
        "hospital", "doctor", "diagnostic", "lab", "pathology", "medicine", "pharma",
        "healthcare", "health", "wellness", "clinic", "dental", "optical"
    )

    private val educationKeywords = listOf(
        "school", "college", "university", "academy", "coaching", "tutor",
        "tuition", "online course", "course fee", "training", "education", "edtech",
        "byjus", "unacademy", "upgrad", "coursera", "udemy", "simplilearn"
    )

    private val entertainmentKeywords = listOf(
        "movie", "cinema", "theatre", "concert", "event", "ticket", "booking", "show",
        "game", "gaming", "playstation", "xbox", "nintendo", "arcade", "amusement",
        "spotify", "netflix", "hotstar", "zee5", "prime video"
    )

    private val merchantKeywords = listOf(
        "swiggy",
        "zomato",
        "blinkit",
        "zepto",
        "netflix",
        "spotify",
        "prime",
        "hotstar",
        "uber",
        "ola",
        "rapido",
        "amazon",
        "flipkart",
        "myntra"
    )


    private val currencyPattern = Regex("(?:₹|Rs\\.?|INR)", RegexOption.IGNORE_CASE)
    private val amountPattern = Regex("(?:₹|Rs\\.?|INR)\\s*([\\d,]+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE)
    private val flexibleAmountPattern = Regex("([\\d,]+(?:\\.\\d{1,2})?)")

    private val phonePattern = Regex("\\b(?:\\+?91[\\s-]?)?[6-9]\\d{9}\\b")
    private val datePattern = Regex("\\b\\d{1,2}[./-]\\d{1,2}[./-]\\d{2,4}\\b")
    private val timePattern = Regex("\\b\\d{1,2}:\\d{2}(?::\\d{2})?\\b")
    private val transactionIdPattern = Regex("\\b(?:txn id|transaction id|txnid|ref(?:erence)? no|upi ref|upi id)\\b", RegexOption.IGNORE_CASE)
    private val transactionIdValuePattern = Regex("\\b(?:txn id|transaction id|txnid|ref(?:erence)? no|upi ref|upi id)[:\\s#-]*([A-Za-z0-9-]{4,40})\\b", RegexOption.IGNORE_CASE)
    private val otpPattern = Regex("\\botp\\b", RegexOption.IGNORE_CASE)

    fun parse(messages: List<SmsMessage>): SmsParseResult {
        val scannedCount = messages.size
        val senderFilteredCount = messages.count { isSenderLikely(it.sender) }
        val keywordFilteredCount = messages.count { isKeywordLikely(it.body) }

        val parsedTransactions = mutableListOf<Transaction>()
        var rejectedCount = 0

        messages.forEachIndexed { index, message ->
            val result = parseSms(message, index)
            if (result == null) {
                rejectedCount += 1
            } else {
                parsedTransactions.add(result)
            }
        }

        val cleanedTransactions = dedupeTransactions(parsedTransactions)
        val acceptedTransactions = cleanedTransactions.filter { !it.lowConfidence }
        val reviewNeededTransactions = cleanedTransactions.filter { it.lowConfidence }
        val parsedCount = cleanedTransactions.size

        Log.d(
            "RoastDebug",
            "SMS parsing summary scanned=$scannedCount senderFiltered=$senderFilteredCount keywordFiltered=$keywordFilteredCount parsed=$parsedCount reviewNeeded=${reviewNeededTransactions.size} rejected=$rejectedCount"
        )

        return SmsParseResult(
            scannedCount = scannedCount,
            senderFilteredCount = senderFilteredCount,
            keywordFilteredCount = keywordFilteredCount,
            parsedCount = parsedCount,
            reviewCount = reviewNeededTransactions.size,
            rejectedCount = rejectedCount,
            acceptedTransactions = acceptedTransactions,
            reviewNeededTransactions = reviewNeededTransactions,
            cleanedTransactions = cleanedTransactions
        )
    }

    private fun parseSms(message: SmsMessage, index: Int): Transaction? {
        val sender = message.sender.trim()
        val body = message.body.trim().replace(Regex("\\s+"), " ")
        val lowerBody = body.lowercase()

        if (isRejectSms(sender, lowerBody)) {
            Log.d("RoastDebug", "SMS rejected because of reject keywords or sender: sender='$sender' body='$body'")
            return null
        }

        val amount = extractAmount(body)
        if (amount == null) {
            Log.d("RoastDebug", "SMS rejected because no valid amount found: sender='$sender' body='$body'")
            return null
        }

        val senderLikely = isSenderLikely(sender)
        val keywordLikely = isKeywordLikely(body)
        val lowConfidence = !senderLikely || !keywordLikely || !currencyPattern.containsMatchIn(body)

        if (!senderLikely && !keywordLikely) {
            Log.d(
                "RoastDebug",
                "SMS rejected because neither sender nor keyword filters matched: sender='$sender' body='$body'"
            )
            return null
        }

        val merchant = detectMerchant(body, sender)
        val (category, confidence) = categorizeMerchantWithKeywords(merchant, body)
        val source = detectSource(sender)

        val transactionId = extractTransactionId(body)

        Log.d(
            "RoastDebug",
            "SMS parsed sender='$sender' source='$source' merchant='$merchant' amount='$amount' transactionId='$transactionId' category='$category'($confidence) timestamp='${message.timestamp}' smsId='${message.id}' lowConfidence=$lowConfidence"
        )

        return Transaction(
            id = message.id?.let { "sms-$it" } ?: "sms-${index + 1}",
            sourceAppOrBank = source,
            merchant = merchant,
            amount = amount,
            transactionId = transactionId,
            category = category,
            rawText = body,
            timestamp = message.timestamp,
            importedAt = System.currentTimeMillis(),
            smsId = message.id,
            lowConfidence = lowConfidence
        )
    }

    private fun isSenderLikely(sender: String): Boolean {
        val lowerSender = sender.lowercase()
        return sourcePatterns.any { lowerSender.contains(it) }
    }

    private fun isKeywordLikely(body: String): Boolean {
        val lowerBody = body.lowercase()
        return paymentKeywords.any { lowerBody.contains(it) }
    }

    private fun isRejectSms(sender: String, body: String): Boolean {
        if (otpPattern.containsMatchIn(body)) return true
        if (rejectKeywords.any { body.contains(it) }) return true
        if (transactionIdPattern.containsMatchIn(body) && !paymentKeywords.any { body.contains(it) }) return true
        if (phonePattern.containsMatchIn(body) && !body.contains("rs") && !body.contains("inr") && !body.contains("₹")) return true
        val lowerSender = sender.lowercase()
        if (merchantKeywords.any { lowerSender.contains(it) } && !paymentKeywords.any { body.contains(it) }) return true
        return false
    }

    private fun extractAmount(body: String): String? {
        amountPattern.find(body)?.let {
            val value = it.groupValues[1].replace(",", "")
            if (isValidAmountValue(value)) return value
        }

        flexibleAmountPattern.findAll(body).forEach { match ->
            val value = match.groupValues[1].replace(",", "")
            if (currencyPattern.containsMatchIn(body) && isValidAmountValue(value)) {
                return value
            }
        }

        return null
    }

    private fun isValidAmountValue(value: String): Boolean {
        if (phonePattern.matches(value)) return false
        if (datePattern.matches(value)) return false
        if (timePattern.matches(value)) return false
        if (!value.matches(Regex("^[0-9]+(?:\\.[0-9]{1,2})?${'$'}"))) return false
        val amount = value.toDoubleOrNull() ?: return false
        return amount >= 1.0 && amount <= 100000.0
    }

    private fun detectMerchant(body: String, sender: String): String {
        val lowerBody = body.lowercase()
        merchantKeywords.forEach { merchant ->
            if (lowerBody.contains(merchant)) {
                return merchant.replaceFirstChar { it.uppercase() }
            }
        }

        val paidTo = Regex("paid to\\s+([A-Za-z0-9 &._-]+)", RegexOption.IGNORE_CASE).find(body)
        if (paidTo != null) {
            return cleanMerchant(paidTo.groupValues[1])
        }

        val toMerchant = Regex("(?:to|at|with)\\s+([A-Za-z0-9 &._-]{3,})", RegexOption.IGNORE_CASE).find(body)
        if (toMerchant != null) {
            return cleanMerchant(toMerchant.groupValues[1])
        }

        return detectSource(sender).replaceFirstChar { it.uppercase() }
    }

    private fun detectSource(sender: String): String {
        val lowerSender = sender.lowercase()
        return sourcePatterns.firstOrNull { lowerSender.contains(it) }
            ?.replaceFirstChar { it.uppercase() }
            ?: sender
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
        return when {
            lower.contains("swiggy") || lower.contains("zomato") || lower.contains("blinkit") || lower.contains("zepto") -> "Food Delivery"
            lower.contains("netflix") || lower.contains("spotify") || lower.contains("prime") || lower.contains("hotstar") -> "Subscription"
            lower.contains("uber") || lower.contains("ola") || lower.contains("rapido") -> "Travel"
            lower.contains("amazon") || lower.contains("flipkart") || lower.contains("myntra") -> "Shopping"
            else -> "Other"
        }
    }

    private fun categorizeMerchantWithKeywords(merchant: String, rawText: String): Pair<String, String> {
        val lowerMerchant = merchant.lowercase()
        val lowerText = rawText.lowercase()

        // Check for exact merchant matches (high confidence)
        when {
            lowerMerchant.contains("swiggy") || lowerMerchant.contains("zomato") ||
            lowerMerchant.contains("blinkit") || lowerMerchant.contains("zepto") -> {
                Log.d("RoastDebug", "Category inferred: Food Delivery (exact match) for merchant='$merchant'")
                return Pair("Food Delivery", "high")
            }
            lowerMerchant.contains("netflix") || lowerMerchant.contains("spotify") ||
            lowerMerchant.contains("prime") || lowerMerchant.contains("hotstar") -> {
                Log.d("RoastDebug", "Category inferred: Subscription (exact match) for merchant='$merchant'")
                return Pair("Subscription", "high")
            }
            lowerMerchant.contains("uber") || lowerMerchant.contains("ola") ||
            lowerMerchant.contains("rapido") -> {
                Log.d("RoastDebug", "Category inferred: Travel (exact match) for merchant='$merchant'")
                return Pair("Travel", "high")
            }
            lowerMerchant.contains("amazon") || lowerMerchant.contains("flipkart") ||
            lowerMerchant.contains("myntra") -> {
                Log.d("RoastDebug", "Category inferred: Shopping (exact match) for merchant='$merchant'")
                return Pair("Shopping", "high")
            }
        }

        // Check for keyword matches in merchant name (medium confidence)
        val keywordCategories = listOf(
            Pair(restaurantKeywords, "Restaurant/Cafe"),
            Pair(groceryKeywords, "Grocery"),
            Pair(travelKeywords, "Travel"),
            Pair(shoppingKeywords, "Shopping"),
            Pair(subscriptionKeywords, "Subscription"),
            Pair(utilityKeywords, "Utilities"),
            Pair(healthcareKeywords, "Healthcare"),
            Pair(educationKeywords, "Education"),
            Pair(entertainmentKeywords, "Entertainment")
        )

        for (keywordCategory in keywordCategories) {
            val keywords = keywordCategory.first
            val category = keywordCategory.second
            if (keywords.any { lowerMerchant.contains(it) }) {
                Log.d("RoastDebug", "Category inferred: $category (merchant keyword) for merchant='$merchant'")
                return Pair(category, "medium")
            }
        }

        // Check for keyword matches in raw SMS text (medium confidence)
        for (keywordCategory in keywordCategories) {
            val keywords = keywordCategory.first
            val category = keywordCategory.second
            if (keywords.any { lowerText.contains(it) }) {
                Log.d("RoastDebug", "Category inferred: $category (text keyword) for merchant='$merchant' text='$rawText'")
                return Pair(category, "medium")
            }
        }

        // Default to Other (low confidence)
        Log.d("RoastDebug", "Category inferred: Other (unknown) for merchant='$merchant'")
        return Pair("Other", "low")
    }

    private fun dedupeTransactions(transactions: List<Transaction>): List<Transaction> {
        val cleaned = mutableListOf<Transaction>()

        transactions.forEach { transaction ->
            val duplicateIndex = cleaned.indexOfFirst { existing ->
                areDuplicates(existing, transaction)
            }

            if (duplicateIndex >= 0) {
                val existing = cleaned[duplicateIndex]
                val preferred = choosePreferredTransaction(existing, transaction)
                if (preferred !== existing) {
                    cleaned[duplicateIndex] = preferred
                    Log.d("RoastDebug", "Duplicate removed: kept transaction with better confidence or reference for amount=${transaction.amount} merchant=${transaction.merchant}")
                } else {
                    Log.d("RoastDebug", "Duplicate removed: skipped duplicate transaction amount=${transaction.amount} merchant=${transaction.merchant}")
                }
            } else {
                cleaned.add(transaction)
            }
        }

        return cleaned
    }

    private fun areDuplicates(first: Transaction, second: Transaction): Boolean {
        val firstAmount = normalizedAmount(first.amount)
        val secondAmount = normalizedAmount(second.amount)
        if (firstAmount == null || secondAmount == null || firstAmount != secondAmount) return false

        val firstTimestamp = first.timestamp
        val secondTimestamp = second.timestamp
        if (firstTimestamp != null && secondTimestamp != null) {
            val diff = abs(firstTimestamp - secondTimestamp)
            if (diff > 5 * 60 * 1000) {
                Log.d(
                    "RoastDebug",
                    "Kept because timestamp far apart amount=${first.amount} first=${firstTimestamp} second=${secondTimestamp}"
                )
                return false
            }
        }

        val firstRef = first.transactionId?.lowercase()?.trim()
        val secondRef = second.transactionId?.lowercase()?.trim()
        if (!firstRef.isNullOrBlank() && !secondRef.isNullOrBlank()) {
            if (firstRef == secondRef) {
                return true
            }
            Log.d(
                "RoastDebug",
                "Kept because different txn id amount=${first.amount} firstRef=$firstRef secondRef=$secondRef"
            )
            return false
        }

        return first.sourceAppOrBank.equals(second.sourceAppOrBank, ignoreCase = true)
            && merchantSimilar(first.merchant, second.merchant)
            && areTimestampsClose(firstTimestamp, secondTimestamp)
    }

    private fun choosePreferredTransaction(existing: Transaction, candidate: Transaction): Transaction {
        if (existing.transactionId != null && candidate.transactionId == null) return existing
        if (existing.transactionId == null && candidate.transactionId != null) return candidate
        if (existing.lowConfidence && !candidate.lowConfidence) return candidate
        if (!existing.lowConfidence && candidate.lowConfidence) return existing
        return existing
    }

    private fun areTimestampsClose(firstTimestamp: Long?, secondTimestamp: Long?): Boolean {
        if (firstTimestamp == null || secondTimestamp == null) return false
        return abs(firstTimestamp - secondTimestamp) <= 5 * 60 * 1000
    }

    private fun merchantSimilar(first: String, second: String): Boolean {
        val normalizedFirst = first.lowercase().replace(Regex("[^a-z0-9 ]"), " ").trim()
        val normalizedSecond = second.lowercase().replace(Regex("[^a-z0-9 ]"), " ").trim()
        if (normalizedFirst.isBlank() || normalizedSecond.isBlank()) return false
        if (normalizedFirst == normalizedSecond) return true
        if (normalizedFirst.contains(normalizedSecond) || normalizedSecond.contains(normalizedFirst)) return true
        val firstTokens = normalizedFirst.split(Regex("\\s+"))
        val secondTokens = normalizedSecond.split(Regex("\\s+"))
        return firstTokens.intersect(secondTokens).size >= 2
    }

    private fun normalizedAmount(amount: String): BigDecimal? {
        return try {
            BigDecimal(amount.replace(",", "")).setScale(2, RoundingMode.UNNECESSARY)
        } catch (_: Exception) {
            null
        }
    }

    private fun extractTransactionId(body: String): String? {
        return transactionIdValuePattern.find(body)?.groups?.get(1)?.value?.trim()?.takeIf { it.isNotBlank() }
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
