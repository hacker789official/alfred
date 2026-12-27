/*
 * Alfred Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.alfred.shared.api.lyrics.romanizer

import com.alfred.shared.utils.XdgUtils
import java.io.File

internal actual fun glyphmindStorageDirectory(): String = File(XdgUtils.getXdgDataHome(), "alfred/glyphmind").absolutePath

internal actual fun removeLegacyJapaneseDictionary() {
    File(XdgUtils.getXdgDataHome(), "alfred/japanese-dictionary").deleteRecursively()
}
