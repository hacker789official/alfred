/*
 * Alfred Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.alfred.desktop.update

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class DesktopUpdateInstallerTest {
    @Test
    fun installerArgumentsAreSilentAndTargetTheExistingInstall() {
        val directory = Files.createTempDirectory("Alfred update ")
        try {
            val installRoot = directory.resolve("Existing Alfred install")
            val logFile = directory.resolve("installer run.log")

            assertEquals(
                listOf(
                    "/VERYSILENT",
                    "/SUPPRESSMSGBOXES",
                    "/NORESTART",
                    "/CLOSEAPPLICATIONS",
                    "/NORESTARTAPPLICATIONS",
                    "/DIR=${installRoot.toAbsolutePath()}",
                    "/LOG=${logFile.toAbsolutePath()}",
                ),
                updateInstallerArguments(installRoot, logFile),
            )
        } finally {
            directory.toFile().deleteRecursively()
        }
    }

    @Test
    fun stableInstallerNamesAreVersionedForEachArchitecture() {
        assertEquals("alfred-installer-windows-x64-1.0.2.exe", windowsInstallerName("1.0.2", "x64"))
        assertEquals("alfred-installer-windows-arm64-1.0.2.exe", windowsInstallerName("1.0.2", "arm64"))
    }

    @Test
    fun bothCurrentAndLegacyExecutableLayoutsAreRecognized() {
        val installRoot = Files.createTempDirectory("Alfred install layouts ")
        try {
            val currentExecutable = installRoot.resolve("Alfred.exe")
            Files.write(currentExecutable, byteArrayOf(0))
            assertEquals(currentExecutable, windowsInstallExecutable(installRoot))

            Files.delete(currentExecutable)
            val legacyExecutable = installRoot.resolve("app").resolve("Alfred.exe")
            Files.createDirectories(legacyExecutable.parent)
            Files.write(legacyExecutable, byteArrayOf(0))
            assertEquals(legacyExecutable, windowsInstallExecutable(installRoot))
        } finally {
            installRoot.toFile().deleteRecursively()
        }
    }
}
