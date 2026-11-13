package com.archeonotex.sync.service

import com.archeonotex.common.enums.VersionCheck
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals


class CheckVersionTest {

    @Test
    fun `the same version is OK`() =
        assertEquals(VersionCheck.OK, checkVersion(base = 3, current = 3, writtenBySameDevice = false))

    @Test
    fun `one version behind, written by the same device, is OK (successor rule)`() =
        assertEquals(VersionCheck.OK, checkVersion(base = 2, current = 3, writtenBySameDevice = true))

    @Test
    fun `one version behind, written by another device, is a CONFLICT`() =
        assertEquals(VersionCheck.CONFLICT, checkVersion(base = 2, current = 3, writtenBySameDevice = false))

    @Test
    fun `two versions behind is a CONFLICT even for the same device`() =
        assertEquals(VersionCheck.CONFLICT, checkVersion(base = 1, current = 3, writtenBySameDevice = true))

    @Test
    fun `a base version the server never issued is BAD_BASE`() =
        assertEquals(VersionCheck.BAD_BASE, checkVersion(base = 5, current = 3, writtenBySameDevice = false))
}