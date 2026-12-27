package fr.leboncoin.core.domain.enums

enum class SyncError {
    /** The server could not be reached. */
    NETWORK,

    /** The server answered with an error status. */
    SERVER,

    /** The answer could not be read. */
    INVALID_DATA,
}
