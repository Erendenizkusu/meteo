package com.denizkusu.meteo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodesTest {

    @Test
    fun `code 0 maps to clear sky`() {
        assertEquals(WeatherCondition.CLEAR_SKY, WeatherCodes.fromCode(0))
    }

    @Test
    fun `overcast and fog map correctly`() {
        assertEquals(WeatherCondition.OVERCAST, WeatherCodes.fromCode(3))
        assertEquals(WeatherCondition.FOG, WeatherCodes.fromCode(45))
        assertEquals(WeatherCondition.FOG, WeatherCodes.fromCode(48))
    }

    @Test
    fun `rain range maps to rain`() {
        listOf(61, 63, 65).forEach {
            assertEquals(WeatherCondition.RAIN, WeatherCodes.fromCode(it))
        }
    }

    @Test
    fun `thunderstorm with hail is distinct from plain thunderstorm`() {
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCodes.fromCode(95))
        assertEquals(WeatherCondition.THUNDERSTORM_HAIL, WeatherCodes.fromCode(96))
        assertEquals(WeatherCondition.THUNDERSTORM_HAIL, WeatherCodes.fromCode(99))
    }

    @Test
    fun `unknown code falls back to UNKNOWN`() {
        assertEquals(WeatherCondition.UNKNOWN, WeatherCodes.fromCode(1234))
        assertEquals(WeatherCondition.UNKNOWN, WeatherCodes.fromCode(-1))
    }
}
