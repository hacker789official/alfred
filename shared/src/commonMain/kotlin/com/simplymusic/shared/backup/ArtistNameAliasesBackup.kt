package com.simplymusic.shared.backup

import com.simplymusic.shared.constants.ArtistNameAliasesJsonKey
import com.simplymusic.shared.settings.ArtistNameAliases
import com.simplymusic.shared.settings.PortableSetting
import com.simplymusic.shared.settings.PortableSettings
import com.simplymusic.shared.settings.SettingType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun PortableSettings?.withLegacyArtistNameAliases(serialized: String): PortableSettings {
    val aliases = ArtistNameAliases.deserialize(serialized)
    val settings = this ?: PortableSettings(entries = emptyList())
    return settings.copy(
        entries =
            settings.entries.filterNot { it.key == ArtistNameAliasesJsonKey } +
                PortableSetting(ArtistNameAliasesJsonKey, SettingType.STRING, Json.encodeToString(aliases)),
    )
}
