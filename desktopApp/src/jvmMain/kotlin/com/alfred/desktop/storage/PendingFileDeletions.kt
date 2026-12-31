/**
 * Alfred Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.alfred.desktop.storage

import java.io.File
import java.io.IOException
import java.nio.file.Files

/** Remembers files that were locked when deleted, so they can be removed on a later start. */
internal class PendingFileDeletions(
    private val list: File,
) {
    fun add(files: List<File>) = write(read() + files.map { it.absolutePath })

    fun retry(keep: Set<String>) {
        val pending = read()
        if (pending.isEmpty()) return
        write(
            pending
                .filter { it !in keep }
                .filter { path ->
                    try {
                        Files.deleteIfExists(File(path).toPath())
                        false
                    } catch (_: IOException) {
                        true
                    }
                }.toSet(),
        )
    }

    private fun read(): Set<String> = if (list.isFile) list.readLines().filter(String::isNotBlank).toSet() else emptySet()

    private fun write(paths: Set<String>) = list.writeText(paths.joinToString("\n"))
}
