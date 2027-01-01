package com.nova.voice

internal object VoiceConfig {
    const val PROVIDER = "LiveKit"
    const val SERVER_URL = "REPLACE_WITH_LIVEKIT_SERVER_URL"
    const val TOKEN_ENDPOINT = "REPLACE_WITH_SECURE_TOKEN_ENDPOINT"
}

internal object NovaEconomyConfig {
    const val DIAMONDS_PER_RECHARGE_COIN = 100
    const val DIAMOND_PER_COIN = 10
    const val DIAMONDS_PER_USD = 150_000
    const val MINIMUM_WITHDRAWAL_DIAMONDS = 500_000
    const val NORMAL_GIFT_RECEIVER_PERCENT = 60
    const val NORMAL_GIFT_PLATFORM_PERCENT = 40
    const val LUCKY_GIFT_RECEIVER_PERCENT = 50
    const val LUCKY_GIFT_PLATFORM_PERCENT = 40
    const val LUCKY_GIFT_POOL_PERCENT = 10
    val rechargePackages = listOf(500 to 50_000, 1_000 to 100_000)

    val regionalRates = listOf(
        "Pakistan" to "280 PKR / USD",
        "India" to "93.78 INR / USD",
        "Bangladesh" to "125.38 BDT / USD",
        "Nepal" to "149.42 NPR / USD"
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
