package fr.leboncoin.core.domain.model

import fr.leboncoin.core.domain.enums.SyncError

sealed interface SyncResult {
    data object Success : SyncResult
    data class Failure(val error: SyncError) : SyncResult
}
