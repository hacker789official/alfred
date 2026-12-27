package com.alfred.shared.settings

import com.alfred.shared.constants.DelegatedSessionDataSyncIdKey
import com.alfred.shared.constants.DelegatedSessionIdKey
import com.alfred.shared.constants.DiscordPendingAuthSessionKey
import com.alfred.shared.constants.LyricsOpenRouterOAuthKey
import com.alfred.shared.constants.LyricsOpenRouterOAuthSessionKey
import com.alfred.shared.constants.RemoteApiClientsKey
import com.alfred.shared.constants.SonosphereTokenKey
import com.alfred.shared.constants.TealAppPasswordKey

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
