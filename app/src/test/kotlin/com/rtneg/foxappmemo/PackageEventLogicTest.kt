package com.rtneg.foxappmemo

import com.rtneg.foxappmemo.data.entity.AppRating
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.packagewatch.PackageEventLogic
import com.rtneg.foxappmemo.packagewatch.PackageEventLogic.AddedAction
import com.rtneg.foxappmemo.packagewatch.PackageEventLogic.RemovedAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for the install/uninstall decision logic.
 */
class PackageEventLogicTest {

    // ── onPackageAdded ────────────────────────────────────────────────────

    @Test
    fun `added registers new non-system app`() {
        assertEquals(
            AddedAction.REGISTER_NEW,
            PackageEventLogic.onPackageAdded(
                enabled = true,
                isSelf = false,
                replacing = false,
                isSystemApp = false,
                hasExistingMemo = false,
            ),
        )
    }

    @Test
    fun `added keeps existing memo on reinstall`() {
        assertEquals(
            AddedAction.MARK_REINSTALLED,
            PackageEventLogic.onPackageAdded(
                enabled = true,
                isSelf = false,
                replacing = false,
                isSystemApp = false,
                hasExistingMemo = true,
            ),
        )
    }

    @Test
    fun `added ignores updates system apps self and disabled feature`() {
        val base = { enabled: Boolean, isSelf: Boolean, replacing: Boolean, isSystem: Boolean ->
            PackageEventLogic.onPackageAdded(enabled, isSelf, replacing, isSystem, false)
        }
        assertEquals(AddedAction.IGNORE, base(false, false, false, false))
        assertEquals(AddedAction.IGNORE, base(true, true, false, false))
        assertEquals(AddedAction.IGNORE, base(true, false, true, false))
        assertEquals(AddedAction.IGNORE, base(true, false, false, true))
    }

    // ── onPackageRemoved ──────────────────────────────────────────────────

    @Test
    fun `removed notifies when memo exists and is unrated`() {
        assertEquals(
            RemovedAction.NOTIFY_WITH_MEMO,
            PackageEventLogic.onPackageRemoved(
                enabled = true,
                isSelf = false,
                replacing = false,
                hasExistingMemo = true,
                existingRating = null,
            ),
        )
    }

    @Test
    fun `removed notifies even without a memo`() {
        assertEquals(
            RemovedAction.NOTIFY_WITHOUT_MEMO,
            PackageEventLogic.onPackageRemoved(
                enabled = true,
                isSelf = false,
                replacing = false,
                hasExistingMemo = false,
                existingRating = null,
            ),
        )
    }

    @Test
    fun `removed stays quiet when already rated`() {
        assertEquals(
            RemovedAction.IGNORE,
            PackageEventLogic.onPackageRemoved(
                enabled = true,
                isSelf = false,
                replacing = false,
                hasExistingMemo = true,
                existingRating = AppRating.LIKE.value,
            ),
        )
    }

    @Test
    fun `removed ignores updates self and disabled feature`() {
        val base = { enabled: Boolean, isSelf: Boolean, replacing: Boolean ->
            PackageEventLogic.onPackageRemoved(enabled, isSelf, replacing, true, null)
        }
        assertEquals(RemovedAction.IGNORE, base(false, false, false))
        assertEquals(RemovedAction.IGNORE, base(true, true, false))
        assertEquals(RemovedAction.IGNORE, base(true, false, true))
    }

    // ── statusForUninstallRating ──────────────────────────────────────────

    @Test
    fun `rating a fresh record maps not-for-me to avoid and others to reconsider`() {
        assertEquals(
            AppStatus.AVOID,
            PackageEventLogic.statusForUninstallRating(AppRating.NOT_FOR_ME, null),
        )
        assertEquals(
            AppStatus.RECONSIDER,
            PackageEventLogic.statusForUninstallRating(AppRating.NORMAL, null),
        )
        assertEquals(
            AppStatus.RECONSIDER,
            PackageEventLogic.statusForUninstallRating(AppRating.LIKE, null),
        )
    }

    @Test
    fun `not-for-me moves an untouched trying record to avoid`() {
        assertEquals(
            AppStatus.AVOID,
            PackageEventLogic.statusForUninstallRating(AppRating.NOT_FOR_ME, AppStatus.TRYING),
        )
    }

    @Test
    fun `other ratings and curated statuses are kept`() {
        assertNull(
            PackageEventLogic.statusForUninstallRating(AppRating.LIKE, AppStatus.TRYING),
        )
        assertNull(
            PackageEventLogic.statusForUninstallRating(AppRating.NOT_FOR_ME, AppStatus.MAIN),
        )
        assertNull(
            PackageEventLogic.statusForUninstallRating(AppRating.NOT_FOR_ME, AppStatus.AVOID),
        )
    }
}
