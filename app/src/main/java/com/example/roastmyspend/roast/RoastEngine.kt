package com.example.roastmyspend.roast

class RoastEngine {

    fun generateRoast(
        totalSpending: Double,
        categoryTotals: Map<String, Double>,
        categoryCounts: Map<String, Int>,
        topCategory: String,
        topMerchant: String
    ): Pair<String, List<String>> {
        val personalityTitle = determinePersonality(totalSpending, categoryTotals, categoryCounts, topCategory)
        val roastLines = generateRoastLines(totalSpending, categoryTotals, categoryCounts, topCategory, topMerchant)
        return Pair(personalityTitle, roastLines)
    }

    private fun determinePersonality(
        totalSpending: Double,
        categoryTotals: Map<String, Double>,
        categoryCounts: Map<String, Int>,
        topCategory: String
    ): String {
        return when {
            totalSpending > 50000 -> "The Ultimate Spender"
            totalSpending > 25000 -> "The Luxury Loop"
            categoryCounts["Subscription"] ?: 0 > 4 -> "The Subscription Addict"
            categoryTotals["Food Delivery"] ?: 0.0 > 8000 -> "The Foodie Explorer"
            categoryTotals["Shopping"] ?: 0.0 > 12000 -> "The Shopaholic"
            topCategory == "Travel" -> "The Wanderlust Warrior"
            topCategory == "Bills" -> "The Responsible Adult"
            else -> "The Budget Surfer"
        }
    }

    private fun generateRoastLines(
        totalSpending: Double,
        categoryTotals: Map<String, Double>,
        categoryCounts: Map<String, Int>,
        topCategory: String,
        topMerchant: String
    ): List<String> {
        val roastLines = mutableListOf<String>()

        if ((categoryTotals["Food Delivery"] ?: 0.0) > 5000) {
            roastLines.add("Swiggy thinks you're emotionally available.")
        }

        val subscriptionCount = categoryCounts["Subscription"] ?: 0
        if (subscriptionCount > 3 || (categoryTotals["Subscription"] ?: 0.0) > 5000) {
            roastLines.add("Bro built an OTT mutual fund.")
        }

        if ((categoryTotals["Shopping"] ?: 0.0) > 10000) {
            roastLines.add("Amazon sees you as recurring revenue.")
        }

        if ((categoryTotals["Restaurant/Cafe"] ?: 0.0) > 8000) {
            roastLines.add("Your local restaurants have your picture on the wall.")
        }

        if ((categoryTotals["Travel"] ?: 0.0) > 12000) {
            roastLines.add("You're basically a travel influencer now.")
        }

        if ((categoryTotals["Bills"] ?: 0.0) > totalSpending * 0.35) {
            roastLines.add("Bills are the real relationship goals.")
        }

        when {
            topMerchant.contains("swiggy", ignoreCase = true) -> {
                roastLines.add("Swiggy's delivery boys know your address by heart.")
            }
            topMerchant.contains("zomato", ignoreCase = true) -> {
                roastLines.add("Zomato thinks you're their most valued customer.")
            }
            topMerchant.contains("amazon", ignoreCase = true) -> {
                roastLines.add("Amazon's algorithm has you figured out.")
            }
            topMerchant.contains("netflix", ignoreCase = true) -> {
                roastLines.add("Netflix and chill, but mostly Netflix.")
            }
        }

        if (topCategory == "Travel" && roastLines.none { it.contains("travel", ignoreCase = true) }) {
            roastLines.add("Your passport is jealous of your wallet.")
        }

        if (roastLines.size < 2) {
            roastLines.add("Your wallet is working overtime this week.")
        }
        if (roastLines.size < 3) {
            roastLines.add("Time to have a serious talk with your spending habits.")
        }

        return roastLines.take(3)
    }
}