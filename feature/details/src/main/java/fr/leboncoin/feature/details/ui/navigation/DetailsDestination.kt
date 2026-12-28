package fr.leboncoin.feature.details.ui.navigation

import kotlinx.serialization.Serializable

/** Only the id travels between screens: the album itself is read from the database. */
@Serializable
data class DetailsDestination(val albumId: Int)
