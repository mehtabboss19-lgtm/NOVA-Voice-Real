package com.nova.voice

internal object NovaOwnerConfig {
    const val EMAIL = "mehtabboss19@gmail.com"
    const val DISPLAY_NAME = "Dark Moon"
}

internal data class CountryEconomy(
    val country: String,
    val currency: String,
    val localPerUsd: String,
    val retailPriceFor20kCoin: String,
    val sellerPriceFor19kCoin: String,
    val paymentMethods: List<String>,
    val firstTargetSalary: String,
    val withdrawalSalary: String
)

internal object NovaEconomyConfig {
    const val COINS_PER_USD_RETAIL = 20_000
    const val COINS_PER_USD_SELLER = 19_000
    const val DIAMONDS_PER_COIN = 5
    const val DIAMONDS_PER_USD = 100_000
    const val RETAIL_PACKAGE_DIAMONDS = 100_000
    const val MINIMUM_WITHDRAWAL_DIAMONDS = 500_000
    const val FIRST_HOST_TARGET_DIAMONDS = 120_000
    const val FIRST_HOST_TARGET_USD_CENTS = 120
    const val WITHDRAWAL_SALARY_USD_CENTS = 500
    const val HOST_PERIOD_DAYS = 15
    const val HOST_MINIMUM_LIVE_DAYS = 3
    const val HOST_MINIMUM_LIVE_HOURS = 6
    const val NORMAL_GIFT_RECEIVER_PERCENT = 60
    const val NORMAL_GIFT_PLATFORM_PERCENT = 40
    const val LUCKY_GIFT_RECEIVER_PERCENT = 50
    const val LUCKY_GIFT_PLATFORM_PERCENT = 40
    const val LUCKY_GIFT_SENDER_PERCENT = 10
    const val OWNER_PLATFORM_SHARE_PERCENT = 40
    const val MANAGEMENT_PLATFORM_SHARE_PERCENT = 25
    const val SERVER_PLATFORM_SHARE_PERCENT = 20
    const val EXTRA_PLATFORM_SHARE_PERCENT = 15
    const val OWNER_GIFT_TOTAL_PERCENT = 16
    const val MANAGEMENT_GIFT_TOTAL_PERCENT = 10
    const val SERVER_GIFT_TOTAL_PERCENT = 8
    const val EXTRA_GIFT_TOTAL_PERCENT = 6

    val countries = listOf(
        CountryEconomy(
            country = "Pakistan",
            currency = "PKR",
            localPerUsd = "280",
            retailPriceFor20kCoin = "340",
            sellerPriceFor19kCoin = "280",
            paymentMethods = listOf("Easypaisa", "JazzCash"),
            firstTargetSalary = "336 PKR",
            withdrawalSalary = "1,400 PKR"
        ),
        CountryEconomy(
            country = "India",
            currency = "INR",
            localPerUsd = "93.78",
            retailPriceFor20kCoin = "114",
            sellerPriceFor19kCoin = "93.78",
            paymentMethods = listOf("UPI", "PhonePe", "Google Pay", "Paytm"),
            firstTargetSalary = "113 INR",
            withdrawalSalary = "469 INR"
        ),
        CountryEconomy(
            country = "Bangladesh",
            currency = "BDT",
            localPerUsd = "125.38",
            retailPriceFor20kCoin = "152",
            sellerPriceFor19kCoin = "125.38",
            paymentMethods = listOf("bKash", "Nagad", "Rocket"),
            firstTargetSalary = "150 BDT",
            withdrawalSalary = "627 BDT"
        ),
        CountryEconomy(
            country = "Nepal",
            currency = "NPR",
            localPerUsd = "149.42",
            retailPriceFor20kCoin = "181",
            sellerPriceFor19kCoin = "149.42",
            paymentMethods = listOf("eSewa", "Khalti", "IME Pay"),
            firstTargetSalary = "179 NPR",
            withdrawalSalary = "747 NPR"
        )
    )

    val giftPlatformSplits = listOf(
        "Owner commission" to OWNER_GIFT_TOTAL_PERCENT,
        "Management salary pool" to MANAGEMENT_GIFT_TOTAL_PERCENT,
        "Server and website" to SERVER_GIFT_TOTAL_PERCENT,
        "Extra expenses" to EXTRA_GIFT_TOTAL_PERCENT
    )

    val sellerSecurityTiers = listOf(
        "Up to $1,000" to "$100",
        "$1,001–$3,000" to "$200",
        "$3,001–$7,000" to "$300",
        "Above $7,000" to "$400"
    )

    val gifts = listOf(
        "Fog Moon" to 100,
        "Red Rose" to 600,
        "Cupid Arrow" to 3_000,
        "Goddess Red" to 5_000,
        "My Heart" to 19_800,
        "Fireworks Castle" to 19_980,
        "Bouquet" to 50_000,
        "Chill Lion" to 500_000,
        "Wolf" to 2_000_000
    )

    val luckyGifts = listOf(
        "LuckyBell" to 10,
        "Mystic Moon" to 10,
        "Lucky Donut" to 30,
        "Clover" to 50,
        "Lucky Crystal" to 100,
        "Lucky Star" to 500,
        "Lucky Cat" to 1_000,
        "Lucky Leo" to 7_777,
        "Lucky Wolf" to 7_777
    )
}

internal object NovaManagementConfig {
    const val OWNER = "Owner"
    val roles = listOf(
        OWNER, "Asia Manager", "Country Manager", "Assistant Manager",
        "CS Leader", "Super Admin", "Admin", "BD Leader", "BD",
        "Agency Owner", "Host", "User", "Security", "Accounts", "HR", "IT", "CS"
    )

    val parentByRole = mapOf(
        "Asia Manager" to OWNER,
        "Country Manager" to "Asia Manager",
        "Assistant Manager" to "Country Manager",
        "CS Leader" to "Assistant Manager",
        "Super Admin" to "CS Leader",
        "Admin" to "Super Admin",
        "BD Leader" to "Admin",
        "BD" to "BD Leader",
        "Agency Owner" to "BD",
        "Host" to "Agency Owner",
        "User" to "Host",
        "Security" to OWNER,
        "Accounts" to OWNER,
        "HR" to OWNER,
        "IT" to OWNER,
        "CS" to "CS Leader"
    )

    val canAddRoles = mapOf(
        OWNER to roles.filterNot { it == OWNER },
        "Asia Manager" to roles.slice(2..10),
        "Country Manager" to roles.slice(3..10),
        "Assistant Manager" to roles.slice(4..10) + "CS",
        "CS Leader" to roles.slice(5..10) + "CS",
        "Super Admin" to roles.slice(6..10),
        "Admin" to roles.slice(7..10),
        "BD Leader" to roles.slice(8..10),
        "BD" to listOf("Agency Owner", "Host"),
        "Agency Owner" to listOf("Host")
    )
}
