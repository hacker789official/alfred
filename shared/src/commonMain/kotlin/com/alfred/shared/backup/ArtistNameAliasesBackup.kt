package com.alfred.shared.backup

import com.alfred.shared.constants.ArtistNameAliasesJsonKey
import com.alfred.shared.settings.ArtistNameAliases
import com.alfred.shared.settings.PortableSetting
import com.alfred.shared.settings.PortableSettings
import com.alfred.shared.settings.SettingType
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
