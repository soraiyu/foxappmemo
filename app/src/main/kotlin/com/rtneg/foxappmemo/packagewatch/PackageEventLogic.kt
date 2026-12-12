package com.rtneg.foxappmemo.packagewatch

import com.rtneg.foxappmemo.data.entity.AppRating
import com.rtneg.foxappmemo.data.entity.AppStatus

/**
 * Pure decision logic for install/uninstall events, split out from the
 * BroadcastReceivers so the branching can be unit-tested without Android.
 */
object PackageEventLogic {

    enum class AddedAction {
        /** Do nothing (feature off, self, update, or system app). */
        IGNORE,

        /** No memo yet: create one with status "trying". */
        REGISTER_NEW,

        /**
         * A memo already exists (reinstall): keep rating/status/memo as-is,
         * only refresh the install/uninstall dates.
         */
        MARK_REINSTALLED,
    }

    enum class RemovedAction {
        /** Do nothing (feature off, self, update, or already rated). */
        IGNORE,

        /** Memo exists and is unrated: ask for a rating via notification. */
        NOTIFY_WITH_MEMO,

        /**
         * No memo (e.g. installed before this feature existed): still ask,
         * using the package name, and create the memo if the user rates.
         */
        NOTIFY_WITHOUT_MEMO,
    }

    fun onPackageAdded(
        enabled: Boolean,
        isSelf: Boolean,
        replacing: Boolean,
        isSystemApp: Boolean,
        hasExistingMemo: Boolean,
    ): AddedAction = when {
        !enabled || isSelf || replacing || isSystemApp -> AddedAction.IGNORE
        hasExistingMemo -> AddedAction.MARK_REINSTALLED
        else -> AddedAction.REGISTER_NEW
    }

    fun onPackageRemoved(
        enabled: Boolean,
        isSelf: Boolean,
        replacing: Boolean,
        hasExistingMemo: Boolean,
        existingRating: Int?,
    ): RemovedAction = when {
        !enabled || isSelf || replacing -> RemovedAction.IGNORE
        // Already rated: the impression is recorded, no need to ask again.
        hasExistingMemo && existingRating != null -> RemovedAction.IGNORE
        hasExistingMemo -> RemovedAction.NOTIFY_WITH_MEMO
        else -> RemovedAction.NOTIFY_WITHOUT_MEMO
    }

    /**
     * Status to apply when the user rates an app from the uninstall
     * notification, or null to keep the current status.
     *
     * @param currentStatus the memo's current status, or null when the memo
     *   is being created by this rating (no memo existed at uninstall time).
     */
    fun statusForUninstallRating(rating: AppRating, currentStatus: AppStatus?): AppStatus? =
        when {
            // Fresh record created at uninstall time.
            currentStatus == null ->
                if (rating == AppRating.NOT_FOR_ME) AppStatus.AVOID else AppStatus.RECONSIDER
            // Untouched auto-registered record rated "not for me":
            // move it to the avoid list, which is the point of recording it.
            currentStatus == AppStatus.TRYING && rating == AppRating.NOT_FOR_ME ->
                AppStatus.AVOID
            else -> null
        }
}
