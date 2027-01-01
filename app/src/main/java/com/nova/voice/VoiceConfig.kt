package com.nova.voice

internal object VoiceConfig {
    // LiveKit server URL and API credentials are returned/used server-side, never embedded here.
    const val PROVIDER = "LiveKit"
    const val SERVER_URL = "REPLACE_WITH_LIVEKIT_SERVER_URL"
    const val TOKEN_ENDPOINT = "REPLACE_WITH_SECURE_TOKEN_ENDPOINT"
    const val TOKEN_FUNCTION = "getLiveKitToken"
}
