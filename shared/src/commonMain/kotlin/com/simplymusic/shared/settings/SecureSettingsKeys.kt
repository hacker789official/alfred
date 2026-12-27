package com.simplymusic.shared.settings

import com.simplymusic.shared.constants.DelegatedSessionDataSyncIdKey
import com.simplymusic.shared.constants.DelegatedSessionIdKey
import com.simplymusic.shared.constants.DiscordPendingAuthSessionKey
import com.simplymusic.shared.constants.LyricsOpenRouterOAuthKey
import com.simplymusic.shared.constants.LyricsOpenRouterOAuthSessionKey
import com.simplymusic.shared.constants.RemoteApiClientsKey
import com.simplymusic.shared.constants.SonosphereTokenKey
import com.simplymusic.shared.constants.TealAppPasswordKey

internal val secureSettingsKeys =
    setOf(
        DiscordPendingAuthSessionKey,
        "innerTubeCookie",
        "visitorData",
        "dataSyncId",
        DelegatedSessionIdKey,
        DelegatedSessionDataSyncIdKey,
        "innerTubeAuthUser",
        "lastFmSession",
        "listenBrainzToken",
        SonosphereTokenKey,
        TealAppPasswordKey,
        "lyricsAiApiKey",
        "lyricsAiApiKeys",
        LyricsOpenRouterOAuthKey,
        LyricsOpenRouterOAuthSessionKey,
        "lyricsDeepLApiKey",
        "accountName",
        "accountEmail",
        "accountChannelHandle",
        "accountThumbnail",
        "discordAccessToken",
        "discordRefreshToken",
        "listenTogetherDesktopSession",
        "listenTogetherServerUrl",
        "listenTogetherCustomServers",
        "listenTogetherServerMetadata",
        "deviceConnectPairedDevices",
        RemoteApiClientsKey,
        "listenTogetherPairedRoomCode",
        "spotifySession",
    )
