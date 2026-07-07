package com.denizkusu.meteo.domain.model

/** A geographic location returned by the geocoding search. */
data class City(
    val id: Long,
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
) {
    /** e.g. "Rotterdam, South Holland, Netherlands" */
    val displayName: String
        get() = listOfNotNull(
            name,
            admin1?.takeIf { it.isNotBlank() && it != name },
            country.takeIf { it.isNotBlank() },
        ).joinToString(", ")

    val subtitle: String
        get() = listOfNotNull(admin1?.takeIf { it != name }, country).joinToString(", ")
}
